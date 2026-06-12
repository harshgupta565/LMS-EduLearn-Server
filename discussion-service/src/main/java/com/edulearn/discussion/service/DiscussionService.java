package com.edulearn.discussion.service;

import com.edulearn.discussion.dto.ReplyRequest;
import com.edulearn.discussion.dto.ThreadRequest;
import com.edulearn.discussion.entity.DiscussionThread;
import com.edulearn.discussion.entity.Reply;

import java.util.List;

public interface DiscussionService {

    DiscussionThread createThread(ThreadRequest request, String authorEmail, Long authorId);

    Reply postReply(ReplyRequest request, String authorEmail, Long authorId);

    List<DiscussionThread> getThreadsByCourse(Long courseId);

    List<DiscussionThread> getThreadsByLesson(Long lessonId);

    List<Reply> getRepliesByThread(Long threadId);

    void upvoteReply(Long replyId);

    void acceptReply(Long replyId, String callerEmail);

    void pinThread(Long threadId);

    void closeThread(Long threadId);

    void deleteThread(Long threadId, String callerEmail, String callerRole);

    void deleteReply(Long replyId, String callerEmail, String callerRole);

    List<DiscussionThread> searchThreads(String keyword);

    long getReplyCount(Long threadId);
}