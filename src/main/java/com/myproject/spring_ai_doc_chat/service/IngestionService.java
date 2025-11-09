package com.myproject.spring_ai_doc_chat.service;

import com.myproject.spring_ai_doc_chat.model.FileUpload;
import com.myproject.spring_ai_doc_chat.repository.FileUploadRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IngestionService {
    private final FileUploadRepository fileUploadRepository;
    private final VectorStore vectorStore;

    @Autowired
    public IngestionService(FileUploadRepository fileUploadRepository, VectorStore vectorStore) {
        this.fileUploadRepository = fileUploadRepository;
        this.vectorStore = vectorStore;
    }

    public UUID uploadAndIngestFile(MultipartFile file) throws Exception {
        FileUpload fileUpload = new FileUpload(file.getOriginalFilename());
        FileUpload saved = fileUploadRepository.save(fileUpload);

        ByteArrayResource resource = new ByteArrayResource(file.getBytes());
        TikaDocumentReader reader = new TikaDocumentReader(resource);
        List<Document> docs = reader.get();

        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> splitDocs = docs.stream()
                .flatMap(doc -> splitter.split(doc).stream())
                .collect(Collectors.toList());

        vectorStore.add(splitDocs);

        return saved.getId();
    }

}
