package com.edulearn.discussion.service;

import com.edulearn.discussion.dto.ReplyRequest;
import com.edulearn.discussion.dto.ThreadRequest;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;
import com.edulearn.discussion.repository.ReplyRepository;
import com.edulearn.discussion.repository.ThreadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DiscussionServiceImpl implements DiscussionService {

    @Autowired
    private ThreadRepository threadRepository;

    @Autowired
    private ReplyRepository replyRepository;

    @Override
    public DiscussionThread createThread(ThreadRequest request,
                                         String authorEmail, Long authorId) {
        DiscussionThread thread = new DiscussionThread();
        thread.setCourseId(request.getCourseId());
        thread.setLessonId(request.getLessonId());
        thread.setAuthorId(authorId);
        thread.setAuthorEmail(authorEmail);
        thread.setTitle(request.getTitle());
        thread.setBody(request.getBody());
        thread.setIsPinned(false);
        thread.setIsClosed(false);
        return threadRepository.save(thread);
    }

    @Override
    public Reply postReply(ReplyRequest request, String authorEmail, Long authorId) {
        DiscussionThread thread = threadRepository.findById(request.getThreadId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Thread not found"));

        if (thread.getIsClosed()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Thread is closed — cannot reply");
        }

        Reply reply = new Reply();
        reply.setThreadId(request.getThreadId());
        reply.setAuthorId(authorId);
        reply.setAuthorEmail(authorEmail);
        reply.setBody(request.getBody());
        reply.setUpvotes(0);
        reply.setIsAccepted(false);
        return replyRepository.save(reply);
    }

    @Override
    public List<DiscussionThread> getThreadsByCourse(Long courseId) {
        return threadRepository.findByCourseIdOrderByIsPinnedDescCreatedAtDesc(courseId);
    }

    @Override
    public List<DiscussionThread> getThreadsByLesson(Long lessonId) {
        return threadRepository.findByLessonId(lessonId);
    }

    @Override
    public List<Reply> getRepliesByThread(Long threadId) {
        return replyRepository.findByThreadIdOrderByUpvotesDesc(threadId);
    }

    @Override
    public void upvoteReply(Long replyId) {
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reply not found"));
        reply.setUpvotes(reply.getUpvotes() + 1);
        replyRepository.save(reply);
    }

    @Override
    public void acceptReply(Long replyId, String callerEmail) {
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reply not found"));

        // Only the thread author can accept a reply as the best answer
        DiscussionThread thread = threadRepository.findById(reply.getThreadId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Thread not found"));

        if (!thread.getAuthorEmail().equals(callerEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the thread author can accept a best answer");
        }

        reply.setIsAccepted(true);
        replyRepository.save(reply);
    }

    @Override
    public void pinThread(Long threadId) {
        DiscussionThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Thread not found"));
        thread.setIsPinned(true);
        threadRepository.save(thread);
    }

    @Override
    public void closeThread(Long threadId) {
        DiscussionThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Thread not found"));
        thread.setIsClosed(true);
        threadRepository.save(thread);
    }

    @Override
    public void deleteThread(Long threadId, String callerEmail, String callerRole) {
        DiscussionThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Thread not found"));

        // Thread author or Instructor/Admin can delete
        if (!thread.getAuthorEmail().equals(callerEmail)
                && !callerRole.equals("Instructor")
                && !callerRole.equals("Admin")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have permission to delete this thread");
        }

        replyRepository.findByThreadId(threadId).forEach(r ->
                replyRepository.deleteById(r.getReplyId()));
        threadRepository.deleteById(threadId);
    }

    @Override
    public void deleteReply(Long replyId, String callerEmail, String callerRole) {
        Reply reply = replyRepository.findById(replyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Reply not found"));

        // Reply author or Instructor/Admin can delete
        if (!reply.getAuthorEmail().equals(callerEmail)
                && !callerRole.equals("Instructor")
                && !callerRole.equals("Admin")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have permission to delete this reply");
        }

        replyRepository.deleteById(replyId);
    }

    @Override
    public List<DiscussionThread> searchThreads(String keyword) {
        return threadRepository.searchByKeyword(keyword);
    }

    @Override
    public long getReplyCount(Long threadId) {
        return replyRepository.countByThreadId(threadId);
    }
}