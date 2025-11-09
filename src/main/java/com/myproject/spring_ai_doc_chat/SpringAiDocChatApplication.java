package com.myproject.spring_ai_doc_chat;

import org.springframework.ai.chat.client.ChatClient; // <-- Add this import
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean; // <-- Add this import

@SpringBootApplication
public class SpringAiDocChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiDocChatApplication.class, args);
    }

    // --- ADD THIS METHOD ---
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
    // ---------------------

}