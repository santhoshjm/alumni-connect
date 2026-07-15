package com.alumniconnect.repository;

import com.alumniconnect.entity.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    Optional<PostLike> findByPostIdAndUserIdAndUserRole(Long postId, Long userId, String userRole);
    boolean existsByPostIdAndUserIdAndUserRole(Long postId, Long userId, String userRole);
    void deleteByPostIdAndUserIdAndUserRole(Long postId, Long userId, String userRole);
}
