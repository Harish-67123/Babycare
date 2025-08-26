// src/main/java/com/babycare/dto/ChatMessageDto.java
package com.examly.demo.babycare.dto;

import jakarta.validation.constraints.NotBlank;

public class ChatMessageDto {
    private Long id;
    
    @NotBlank
    private String messageText;
    
    private String sender;
    private String timestamp;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getMessageText() { return messageText; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}