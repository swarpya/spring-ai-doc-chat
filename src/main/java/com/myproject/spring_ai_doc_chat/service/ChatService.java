package com.myproject.spring_ai_doc_chat.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    private static final String RAG_PROMPT_TEMPLATE =
            "You are a helpful assistant. You are given a user's question and a set of context documents. " +
                    "Your answer should be based only on the provided context. If the context does not contain the answer, say I don't know. " +
                    "Here is the context: {context} Here is the user's question: {question}";

    @Autowired // If using constructor injection, this is optional in recent Spring
    public ChatService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    public String chatWithFile(UUID fileId, String userQuery) {
        // 1. Retrieve relevant documents using a filtered vector search
        String filter = String.valueOf(new FilterExpressionBuilder().eq("fileid", fileId.toString()).build());
        SearchRequest searchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(4)
                .filterExpression(filter)
                .build();

        List<Document> relevantDocuments = vectorStore.similaritySearch(searchRequest);

        if (relevantDocuments.isEmpty()) {
            return "I'm sorry, I couldn't find any relevant information in that file to answer your question.";
        }

        // 2. Build augmented prompt
        String context = relevantDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("---"));

        PromptTemplate promptTemplate = new PromptTemplate(RAG_PROMPT_TEMPLATE);

        Prompt prompt = promptTemplate.create(Map.of(
                "context", context,
                "question", userQuery
        ));

        // 3. Send to chat client and return the result
        return chatClient.prompt(prompt).call().content();
    }
}
