package com.alumniconnect.repository;

import com.alumniconnect.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByChatRoomIdOrderByTimestampAsc(String chatRoomId);
    long countByChatRoomIdAndSenderIdNotAndIsSeenFalse(String chatRoomId, Long senderId);
}
