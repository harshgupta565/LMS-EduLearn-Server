package com.edulearn.discussion.controller;

import com.edulearn.discussion.dto.ReplyRequest;
import com.edulearn.discussion.dto.ThreadRequest;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import com.edulearn.discussion.service.DiscussionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    @Autowired
    private DiscussionService discussionService;

    // POST /api/discussions/threads — authorId and email from JWT
    @PostMapping("/threads")
    public ResponseEntity<DiscussionThread> createThread(
            @Valid @RequestBody ThreadRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long authorId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(discussionService.createThread(request, email, authorId));
    }

    // GET /api/discussions/threads/course/{courseId}
    @GetMapping("/threads/course/{courseId}")
    public ResponseEntity<List<DiscussionThread>> getThreadsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(discussionService.getThreadsByCourse(courseId));
    }

    // GET /api/discussions/threads/lesson/{lessonId}
    @GetMapping("/threads/lesson/{lessonId}")
    public ResponseEntity<List<DiscussionThread>> getThreadsByLesson(
            @PathVariable Long lessonId) {
        return ResponseEntity.ok(discussionService.getThreadsByLesson(lessonId));
    }

    // GET /api/discussions/threads/search
    @GetMapping("/threads/search")
    public ResponseEntity<List<DiscussionThread>> searchThreads(
            @RequestParam String keyword) {
        return ResponseEntity.ok(discussionService.searchThreads(keyword));
    }

    // PUT /api/discussions/threads/{threadId}/pin — Instructor/Admin only (SecurityConfig)
    @PutMapping("/threads/{threadId}/pin")
    public ResponseEntity<String> pinThread(
            @PathVariable Long threadId) {
        discussionService.pinThread(threadId);
        return ResponseEntity.ok("Thread pinned successfully!");
    }

    // PUT /api/discussions/threads/{threadId}/close — Instructor/Admin only (SecurityConfig)
    @PutMapping("/threads/{threadId}/close")
    public ResponseEntity<String> closeThread(
            @PathVariable Long threadId) {
        discussionService.closeThread(threadId);
        return ResponseEntity.ok("Thread closed successfully!");
    }

    // DELETE /api/discussions/threads/{threadId} — own thread or Instructor/Admin
    @DeleteMapping("/threads/{threadId}")
    public ResponseEntity<String> deleteThread(
            @PathVariable Long threadId,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
        discussionService.deleteThread(threadId, email, role);
        return ResponseEntity.ok("Thread deleted successfully!");
    }

    // POST /api/discussions/replies — authorId and email from JWT
    @PostMapping("/replies")
    public ResponseEntity<Reply> postReply(
            @Valid @RequestBody ReplyRequest request,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        Long authorId = (Long) authentication.getCredentials();
        return ResponseEntity.ok(discussionService.postReply(request, email, authorId));
    }

    // GET /api/discussions/replies/thread/{threadId}
    @GetMapping("/replies/thread/{threadId}")
    public ResponseEntity<List<Reply>> getRepliesByThread(
            @PathVariable Long threadId) {
        return ResponseEntity.ok(discussionService.getRepliesByThread(threadId));
    }

    // PUT /api/discussions/replies/{replyId}/upvote — any authenticated user
    @PutMapping("/replies/{replyId}/upvote")
    public ResponseEntity<String> upvoteReply(
            @PathVariable Long replyId) {
        discussionService.upvoteReply(replyId);
        return ResponseEntity.ok("Reply upvoted successfully!");
    }

    // PUT /api/discussions/replies/{replyId}/accept — thread author only (enforced in service)
    @PutMapping("/replies/{replyId}/accept")
    public ResponseEntity<String> acceptReply(
            @PathVariable Long replyId,
            @AuthenticationPrincipal String email) {
        discussionService.acceptReply(replyId, email);
        return ResponseEntity.ok("Reply accepted as best answer!");
    }

    // DELETE /api/discussions/replies/{replyId} — own reply or Instructor/Admin
    @DeleteMapping("/replies/{replyId}")
    public ResponseEntity<String> deleteReply(
            @PathVariable Long replyId,
            @AuthenticationPrincipal String email,
            Authentication authentication) {
        String role = authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
        discussionService.deleteReply(replyId, email, role);
        return ResponseEntity.ok("Reply deleted successfully!");
    }

    // GET /api/discussions/replies/thread/{threadId}/count
    @GetMapping("/replies/thread/{threadId}/count")
    public ResponseEntity<Long> getReplyCount(
            @PathVariable Long threadId) {
        return ResponseEntity.ok(discussionService.getReplyCount(threadId));
    }
}