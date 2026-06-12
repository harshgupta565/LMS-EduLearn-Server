package com.edulearn.lesson.service;

import com.edulearn.lesson.client.CourseClient;
import com.edulearn.lesson.dto.LessonRequest;
import com.edulearn.lesson.dto.ResourceRequest;
import com.edulearn.lesson.entity.Lesson;
import com.edulearn.lesson.entity.Resource;
import com.edulearn.lesson.repository.LessonRepository;
import com.edulearn.lesson.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private CourseClient courseClient;

    @Override
    public Lesson addLesson(LessonRequest request, String instructorEmail) {
        courseClient.verifyInstructorOwnership(request.getCourseId(), instructorEmail);

        Lesson lesson = new Lesson();
        lesson.setCourseId(request.getCourseId());
        lesson.setTitle(request.getTitle());
        lesson.setContentType(request.getContentType());
        lesson.setContentUrl(request.getContentUrl());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDescription(request.getDescription());
        lesson.setIsPreview(request.getIsPreview());
        lesson.setInstructorEmail(instructorEmail);
        return lessonRepository.save(lesson);
    }

    @Override
    public List<Lesson> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId);
    }

    @Override
    public Lesson getLessonById(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found"));
    }

    @Override
    public Lesson updateLesson(Long lessonId, LessonRequest request) {
        Lesson lesson = getLessonById(lessonId);
        lesson.setTitle(request.getTitle());
        lesson.setContentType(request.getContentType());
        lesson.setContentUrl(request.getContentUrl());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDescription(request.getDescription());
        lesson.setIsPreview(request.getIsPreview());
        return lessonRepository.save(lesson);
    }

    @Override
    public void deleteLesson(Long lessonId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found");
        }
        lessonRepository.deleteById(lessonId);
    }

    @Override
    public List<Lesson> reorderLessons(Long courseId, List<Long> lessonIds) {
        List<Lesson> lessons = lessonRepository.findByCourseId(courseId);
        for (int i = 0; i < lessonIds.size(); i++) {
            final int index = i;
            Long id = lessonIds.get(i);
            lessons.stream()
                    .filter(l -> l.getLessonId().equals(id))
                    .findFirst()
                    .ifPresent(l -> l.setOrderIndex(index + 1));
        }
        return lessonRepository.saveAll(lessons);
    }

    @Override
    public Resource addResource(ResourceRequest request, String instructorEmail) {
        // Verify the lesson exists and the caller owns it
        verifyOwnership(request.getLessonId(), instructorEmail);

        Resource resource = new Resource();
        resource.setLessonId(request.getLessonId());
        resource.setName(request.getName());
        resource.setFileUrl(request.getFileUrl());
        resource.setFileType(request.getFileType());
        resource.setSizeKb(request.getSizeKb());
        return resourceRepository.save(resource);
    }

    @Override
    public void removeResource(Long resourceId, String instructorEmail) {
        Resource resource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found"));

        // Verify the caller owns the parent lesson before deleting
        verifyOwnership(resource.getLessonId(), instructorEmail);
        resourceRepository.deleteById(resourceId);
    }

    @Override
    public List<Resource> getResourcesByLesson(Long lessonId) {
        return resourceRepository.findByLessonId(lessonId);
    }

    @Override
    public List<Lesson> getPreviewLessons(Long courseId) {
        return lessonRepository.findByCourseIdAndIsPreview(courseId, true);
    }

    @Override
    public long countLessons(Long courseId) {
        return lessonRepository.countByCourseId(courseId);
    }

    @Override
    public void verifyOwnership(Long lessonId, String instructorEmail) {
        Lesson lesson = getLessonById(lessonId);
        if (!lesson.getInstructorEmail().equals(instructorEmail)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have permission to modify this lesson");
        }
    }
}