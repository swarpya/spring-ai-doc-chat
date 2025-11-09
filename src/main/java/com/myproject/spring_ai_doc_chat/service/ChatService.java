package com.myproject.spring_ai_doc_chat.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired; // <-- Can remove this if only for constructor
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    // --- 1. DECLARE FIELDS (FINAL) ---
    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    // This is the RAG prompt template.
    private static final String RAG_PROMPT_TEMPLATE = """
            You are a helpful assistant. You are given a user's question
            and a set of context documents.
            
            Your answer should be based *only* on the provided context.
            If the context does not contain the answer, say "I don't know".
            
            Here is the context:
            {context}
            
            Here is the user's question:
            {question}
            """;

    // --- 2. CREATE CONSTRUCTOR FOR INJECTION ---
    @Autowired // <-- Add @Autowired here
    public ChatService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }


    public String chatWithFile(UUID fileId, String userQuery) {
        log.info("Chat request for fileId: {} with query: '{}'", fileId, userQuery);

        // 1. RETRIEVE: Find relevant documents from our vector store
        List<Document> relevantDocuments = retrieveRelevantDocuments(fileId, userQuery);

        if (relevantDocuments.isEmpty()) {
            log.warn("No relevant documents found for fileId: {}", fileId);
            return "I'm sorry, I couldn't find any relevant information in that file to answer your question.";
        }

        // 2. AUGMENT: Create the prompt with the retrieved context
        String context = relevantDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n---\n"));

        PromptTemplate promptTemplate = new PromptTemplate(RAG_PROMPT_TEMPLATE);
        Prompt prompt = promptTemplate.create(Map.of(
                "context", context,
                "question", userQuery
        ));

        // 3. GENERATE: Send the augmented prompt to Groq
        log.info("Sending augmented prompt to Groq...");
        return chatClient.prompt(prompt)
                .call()
                .content();
    }


    private List<Document> retrieveRelevantDocuments(UUID fileId, String query) {
        log.debug("Retrieving documents for fileId: {} and query: '{}'", fileId, query);

        var filterBuilder = new FilterExpressionBuilder();
        var filter = filterBuilder.eq("file_id", fileId.toString()).build();

        // Use the correct builder pattern for your version
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(4)
                .filterExpression(filter)
                .build();

        // Perform the similarity search
        return vectorStore.similaritySearch(searchRequest);
    }
}