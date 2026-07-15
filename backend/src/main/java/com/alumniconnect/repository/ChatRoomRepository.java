package com.alumniconnect.repository;

import com.alumniconnect.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, String> {
    List<ChatRoom> findByStudentId(Long studentId);
    List<ChatRoom> findByAlumniId(Long alumniId);
}
