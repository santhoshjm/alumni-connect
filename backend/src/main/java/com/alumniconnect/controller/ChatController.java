package com.alumniconnect.controller;

import com.alumniconnect.entity.ChatRoom;
import com.alumniconnect.entity.Message;
import com.alumniconnect.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<ChatRoom>> getChatRooms(@RequestParam Long userId, @RequestParam String role) {
        return ResponseEntity.ok(chatService.getChatRoomsForUser(userId, role));
    }

    @PostMapping("/rooms")
    public ResponseEntity<ChatRoom> getOrCreateChatRoom(@RequestParam Long studentId, @RequestParam Long alumniId) {
        return ResponseEntity.ok(chatService.getOrCreateChatRoom(studentId, alumniId));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<Message>> getChatHistory(@PathVariable String roomId) {
        return ResponseEntity.ok(chatService.getChatHistory(roomId));
    }

    @PostMapping("/rooms/{roomId}/seen")
    public ResponseEntity<Map<String, String>> markSeen(@PathVariable String roomId, @RequestParam Long recipientId) {
        chatService.markMessagesAsSeen(roomId, recipientId);
        return ResponseEntity.ok(Map.of("message", "Messages marked as seen."));
    }
}
