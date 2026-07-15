package com.alumniconnect.service;

import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.ChatRoom;
import com.alumniconnect.entity.Message;
import com.alumniconnect.entity.Student;
import com.alumniconnect.repository.AlumniRepository;
import com.alumniconnect.repository.ChatRoomRepository;
import com.alumniconnect.repository.MessageRepository;
import com.alumniconnect.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;

    public ChatService(ChatRoomRepository chatRoomRepository,
                       MessageRepository messageRepository,
                       StudentRepository studentRepository,
                       AlumniRepository alumniRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.messageRepository = messageRepository;
        this.studentRepository = studentRepository;
        this.alumniRepository = alumniRepository;
    }

    public ChatRoom getOrCreateChatRoom(Long studentId, Long alumniId) {
        String roomId = "student_" + studentId + "_alumni_" + alumniId;
        Optional<ChatRoom> existing = chatRoomRepository.findById(roomId);
        
        if (existing.isPresent()) {
            return existing.get();
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new RuntimeException("Alumni not found"));

        ChatRoom chatRoom = new ChatRoom(roomId, student, alumni);
        return chatRoomRepository.save(chatRoom);
    }

    public Message saveMessage(String chatRoomId, Long senderId, String senderRole, String content) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new RuntimeException("Chat room not found"));

        Message message = new Message();
        message.setChatRoom(chatRoom);
        message.setSenderId(senderId);
        message.setSenderRole(senderRole);
        message.setContent(content);
        message.setSeen(false);

        return messageRepository.save(message);
    }

    public List<Message> getChatHistory(String chatRoomId) {
        return messageRepository.findByChatRoomIdOrderByTimestampAsc(chatRoomId);
    }

    public void markMessagesAsSeen(String chatRoomId, Long recipientId) {
        List<Message> messages = messageRepository.findByChatRoomIdOrderByTimestampAsc(chatRoomId);
        boolean changed = false;
        for (Message msg : messages) {
            if (!msg.getSenderId().equals(recipientId) && !msg.isSeen()) {
                msg.setSeen(true);
                changed = true;
            }
        }
        if (changed) {
            messageRepository.saveAll(messages);
        }
    }

    public List<ChatRoom> getChatRoomsForUser(Long userId, String role) {
        if ("student".equalsIgnoreCase(role)) {
            return chatRoomRepository.findByStudentId(userId);
        } else {
            return chatRoomRepository.findByAlumniId(userId);
        }
    }
}
