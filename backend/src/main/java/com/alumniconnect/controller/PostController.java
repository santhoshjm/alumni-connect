package com.alumniconnect.controller;

import com.alumniconnect.entity.Comment;
import com.alumniconnect.entity.Post;
import com.alumniconnect.service.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @PostMapping
    public ResponseEntity<Post> createPost(@RequestParam Long alumniId,
                                           @RequestBody Map<String, String> body) {
        Post post = postService.createPost(
                alumniId,
                body.get("content"),
                body.get("imageUrl"),
                body.get("postType")
        );
        return ResponseEntity.ok(post);
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<Post> toggleLike(@PathVariable Long id,
                                           @RequestParam Long userId,
                                           @RequestParam String userRole) {
        Post post = postService.toggleLike(id, userId, userRole);
        return ResponseEntity.ok(post);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> addComment(@PathVariable Long id,
                                              @RequestParam Long commenterId,
                                              @RequestParam String commenterName,
                                              @RequestParam String commenterRole,
                                              @RequestBody Map<String, String> body) {
        Comment comment = postService.addComment(
                id,
                commenterId,
                commenterName,
                commenterRole,
                body.get("content")
        );
        return ResponseEntity.ok(comment);
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getComments(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.ok(Map.of("message", "Post deleted successfully."));
    }
}
