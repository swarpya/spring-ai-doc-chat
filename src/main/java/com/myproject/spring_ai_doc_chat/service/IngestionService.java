package com.myproject.spring_ai_doc_chat.service;

import com.myproject.spring_ai_doc_chat.model.FileUpload;
import com.myproject.spring_ai_doc_chat.repository.FileUploadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    // --- 1. DECLARE FINAL FIELDS ---
    private final FileUploadRepository fileUploadRepository;
    private final VectorStore vectorStore;

    // --- 2. USE CONSTRUCTOR INJECTION ---
    @Autowired
    public IngestionService(FileUploadRepository fileUploadRepository, VectorStore vectorStore) {
        this.fileUploadRepository = fileUploadRepository;
        this.vectorStore = vectorStore;
    }

    public UUID ingestFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        log.info("Processing file: {}", originalFilename);

        // 1. Save file metadata to our regular "file_uploads" table
        FileUpload fileUpload = new FileUpload(originalFilename);
        fileUpload = fileUploadRepository.save(fileUpload);
        UUID fileId = fileUpload.getId();
        log.info("Saved new file metadata with ID: {}", fileId);

        try {
            // 2. EXTRACT: Use Tika to read the file into a Spring AI Document
            TikaDocumentReader documentReader = new TikaDocumentReader(file.getResource());
            List<Document> documents = documentReader.get();

            // 3. TRANSFORM: Split the document into smaller chunks
            TokenTextSplitter textSplitter = new TokenTextSplitter(500, 20, 5, 10000, true);
            List<Document> splitDocuments = textSplitter.apply(documents);

            // 4. LOAD: Add fileId to each chunk's metadata
            List<Document> documentsToStore = splitDocuments.stream().map(doc -> {
                doc.getMetadata().put("file_id", fileId.toString());
                doc.getMetadata().put("file_name", originalFilename);
                return doc;
            }).collect(Collectors.toList());

            log.info("Adding {} document chunks to vector store...", documentsToStore.size());

            // 5. LOAD: Add all chunks to the vector store in one go
            vectorStore.add(documentsToStore);

            log.info("Successfully ingested file {}.", originalFilename);
            return fileId;

        } catch (Exception e) {
            log.error("Error processing file", e);
            // Optional: Add cleanup logic here, e.g., delete the fileUpload record
            throw new RuntimeException("Failed to ingest file", e);
        }
    }
}