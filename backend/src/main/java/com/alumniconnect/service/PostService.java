package com.alumniconnect.service;

import com.alumniconnect.entity.Alumni;
import com.alumniconnect.entity.Comment;
import com.alumniconnect.entity.Post;
import com.alumniconnect.entity.PostLike;
import com.alumniconnect.repository.AlumniRepository;
import com.alumniconnect.repository.CommentRepository;
import com.alumniconnect.repository.PostLikeRepository;
import com.alumniconnect.repository.PostRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final PostLikeRepository postLikeRepository;
    private final AlumniRepository alumniRepository;

    public PostService(PostRepository postRepository,
                       CommentRepository commentRepository,
                       PostLikeRepository postLikeRepository,
                       AlumniRepository alumniRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.postLikeRepository = postLikeRepository;
        this.alumniRepository = alumniRepository;
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    public Post createPost(Long alumniId, String content, String imageUrl, String postType) {
        Alumni alumni = alumniRepository.findById(alumniId)
                .orElseThrow(() -> new RuntimeException("Alumni not found"));

        Post post = new Post();
        post.setAlumni(alumni);
        post.setContent(content);
        post.setImageUrl(imageUrl);
        post.setPostType(postType != null ? postType : "GENERAL");
        return postRepository.save(post);
    }

    @Transactional
    public Post toggleLike(Long postId, Long userId, String userRole) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (postLikeRepository.existsByPostIdAndUserIdAndUserRole(postId, userId, userRole)) {
            postLikeRepository.deleteByPostIdAndUserIdAndUserRole(postId, userId, userRole);
            post.setLikesCount(Math.max(0, post.getLikesCount() - 1));
        } else {
            PostLike postLike = new PostLike();
            postLike.setPost(post);
            postLike.setUserId(userId);
            postLike.setUserRole(userRole);
            postLikeRepository.save(postLike);
            post.setLikesCount(post.getLikesCount() + 1);
        }

        return postRepository.save(post);
    }

    public Comment addComment(Long postId, Long commenterId, String name, String role, String content) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setCommenterId(commenterId);
        comment.setCommenterName(name);
        comment.setCommenterRole(role);
        comment.setContent(content);

        Comment saved = commentRepository.save(comment);

        post.setCommentsCount(post.getCommentsCount() + 1);
        postRepository.save(post);

        return saved;
    }

    public List<Comment> getComments(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }
}
