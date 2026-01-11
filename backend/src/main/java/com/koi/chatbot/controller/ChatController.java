package com.koi.chatbot.controller;

import com.koi.chatbot.dto.ChatRequest;
import com.koi.chatbot.dto.ChatResponse;
import com.koi.chatbot.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // Simple GET check
    @GetMapping
    public String info() {
        return "KOI Chatbot Chat API is running. Use POST with JSON { userId, message } to chat.";
    }

    // Main chat endpoint
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.handleChat(request);
    }
}
