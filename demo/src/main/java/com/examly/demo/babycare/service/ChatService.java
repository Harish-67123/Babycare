// src/main/java/com/babycare/service/ChatService.java
package com.examly.demo.babycare.service;

import com.examly.demo.babycare.dto.ChatMessageDto;
import com.examly.demo.babycare.entity.ChatMessage;
import com.examly.demo.babycare.entity.User;
import com.examly.demo.babycare.repository.ChatMessageRepository;
import com.examly.demo.babycare.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public List<ChatMessageDto> getUserChatHistory() {
        User currentUser = getCurrentUser();
        return chatMessageRepository.findByUserOrderByCreatedAtAsc(currentUser)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public ChatMessageDto sendMessage(ChatMessageDto messageDto) {
        User currentUser = getCurrentUser();
        
        // Save user message
        ChatMessage userMessage = new ChatMessage(messageDto.getMessageText(), "user", currentUser);
        chatMessageRepository.save(userMessage);
        
        // Generate bot response
        String botResponse = generateBotResponse(messageDto.getMessageText());
        ChatMessage botMessage = new ChatMessage(botResponse, "bot", currentUser);
        chatMessageRepository.save(botMessage);
        
        return convertToDto(userMessage);
    }
    
    public ChatMessageDto sendBotResponse(String userMessageText) {
        User currentUser = getCurrentUser();
        String botResponse = generateBotResponse(userMessageText);
        ChatMessage botMessage = new ChatMessage(botResponse, "bot", currentUser);
        chatMessageRepository.save(botMessage);
        return convertToDto(botMessage);
    }
    
    private String generateBotResponse(String userMessage) {
        String message = userMessage.toLowerCase();
        
        // Sleep-related responses
        if (message.contains("sleep") || message.contains("night") || message.contains("bedtime")) {
            if (message.contains("8 month") || message.contains("8-month")) {
                return "Sleep issues are common at 8 months! Here are some gentle tips: 1) Establish a consistent bedtime routine 2) Ensure the room is dark and cool 3) Try white noise 4) Consider sleep training methods. Would you like specific guidance on any of these?";
            }
            return "For better sleep, try establishing a consistent bedtime routine, ensuring the room is dark and cool, and consider using white noise. What's your baby's age so I can give more specific advice?";
        }
        
        // Feeding-related responses
        if (message.contains("feeding") || message.contains("schedule")) {
            if (message.contains("6 month") || message.contains("6-month")) {
                return "At 6 months, babies typically eat every 3-4 hours. Here's a sample schedule: 6 AM - morning feed, 10 AM - solid breakfast, 12 PM - lunch, 3 PM - afternoon feed, 6 PM - dinner, 8 PM - bedtime feed. Remember to introduce one new food at a time!";
            }
            return "Feeding schedules vary by age. Could you tell me how old your baby is so I can provide a more specific feeding schedule?";
        }
        
        // Crying-related responses
        if (message.contains("crying") || message.contains("cry") || message.contains("fussy")) {
            return "I understand how stressful constant crying can be! Let's check the basics: Is baby hungry, tired, needs diaper change, too hot/cold, overstimulated, or gassy? Try the 5 S's: Swaddle, Side/stomach position, Shush, Swing, Suck. How old is your baby?";
        }
        
        // Fever responses
        if (message.contains("fever") || message.contains("temperature")) {
            return "A fever needs attention. For babies under 3 months, contact your doctor immediately. For older babies: offer plenty of fluids, dress lightly, use infant acetaminophen/ibuprofen as directed, and monitor closely. Call your doctor if fever persists, baby seems very unwell, or you're concerned. What's the exact temperature?";
        }
        
        // Greetings
        if (message.contains("hello") || message.contains("hi") || message.contains("hey")) {
            return "Hello! I'm your AI baby care assistant. I'm here to help with any questions about feeding, sleep, development, health concerns, or general baby care. What would you like to know?";
        }
        
        // Default response
        return "Thanks for your message! I'm here to help with baby care questions including feeding, sleep, development, health concerns, and general baby care tips. Could you tell me more about what specific area you'd like help with?";
    }
    
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    private ChatMessageDto convertToDto(ChatMessage message) {
        ChatMessageDto dto = new ChatMessageDto();
        dto.setId(message.getId());
        dto.setMessageText(message.getMessageText());
        dto.setSender(message.getSender());
        dto.setTimestamp(message.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm")));
        return dto;
    }
}