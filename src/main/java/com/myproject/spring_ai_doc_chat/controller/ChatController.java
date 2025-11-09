package com.myproject.spring_ai_doc_chat.controller;

import com.myproject.spring_ai_doc_chat.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chatWithFile(
            @RequestBody ChatRequest chatRequest) {

        try {
            UUID fileId = UUID.fromString(chatRequest.getFileId());
            String response = chatService.chatWithFile(fileId, chatRequest.getQuery());
            return ResponseEntity.ok(Map.of("response", response));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid fileId format."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}

