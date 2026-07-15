package com.alumniconnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chat_room_id", nullable = false)
    private ChatRoom chatRoom;

    private Long senderId;
    
    private String senderRole; // STUDENT, ALUMNI

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private boolean isSeen = false;

    private LocalDateTime timestamp = LocalDateTime.now();
}
