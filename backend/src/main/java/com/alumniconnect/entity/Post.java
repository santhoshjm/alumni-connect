package com.alumniconnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "alumni_id", nullable = false)
    private Alumni alumni;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private String imageUrl;

    private String postType = "GENERAL"; // CAREER_TIP, INTERVIEW_EXPERIENCE, SUCCESS_STORY, INTERNSHIP_ADVICE, GENERAL

    private LocalDateTime createdAt = LocalDateTime.now();

    private int likesCount = 0;
    
    private int commentsCount = 0;
}
