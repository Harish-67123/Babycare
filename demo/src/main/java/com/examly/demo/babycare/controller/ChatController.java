// src/main/java/com/babycare/controller/ChatController.java
package com.examly.demo.babycare.controller;

import com.examly.demo.babycare.entity.ChatMessage;

import com.examly.demo.babycare.dto.ChatMessageDto;
import com.examly.demo.babycare.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @GetMapping("/history")
    public ResponseEntity<List<ChatMessageDto>> getChatHistory() {
        List<ChatMessageDto> messages = chatService.getUserChatHistory();
        return ResponseEntity.ok(messages);
    }
    
    @PostMapping("/send")
    public ResponseEntity<ChatMessageDto[]> sendMessage(@Valid @RequestBody ChatMessageDto messageDto) {
        ChatMessageDto userMessage = chatService.sendMessage(messageDto);
        ChatMessageDto botResponse = chatService.sendBotResponse(messageDto.getMessageText());
        return ResponseEntity.ok(new ChatMessageDto[]{userMessage, botResponse});
    }
}