package com.lms.service;

import com.lms.dto.LessonDTO;
import com.lms.entity.Course;
import com.lms.entity.Lesson;
import com.lms.entity.User;
import com.lms.repository.CourseRepository;
import com.lms.repository.LessonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private LessonService lessonService;

    private Course course;
    private Lesson lesson1;
    private Lesson lesson2;

    @BeforeEach
    void setUp() {
        User instructor = new User();
        instructor.setId(10L);
        instructor.setName("Instructor");

        course = new Course();
        course.setId(1L);
        course.setTitle("Test Course");
        course.setInstructor(instructor);

        lesson1 = new Lesson();
        lesson1.setId(101L);
        lesson1.setTitle("Introduction");
        lesson1.setContent("Welcome to the course");
        lesson1.setOrderIndex(1);
        lesson1.setDurationMinutes(30);
        lesson1.setCourse(course);

        lesson2 = new Lesson();
        lesson2.setId(102L);
        lesson2.setTitle("Chapter 1");
        lesson2.setContent("First chapter content");
        lesson2.setOrderIndex(2);
        lesson2.setDurationMinutes(45);
        lesson2.setCourse(course);
    }

    @Test
    void getLessonsByCourse_ReturnsList() {
        when(lessonRepository.findByCourseIdOrderByOrderIndexAsc(1L))
                .thenReturn(Arrays.asList(lesson1, lesson2));

        List<LessonDTO> result = lessonService.getLessonsByCourse(1L);

        assertEquals(2, result.size());
        assertEquals("Introduction", result.get(0).getTitle());
        assertEquals("Chapter 1", result.get(1).getTitle());
        assertEquals(1, result.get(0).getOrderIndex());
        assertEquals(2, result.get(1).getOrderIndex());
    }

    @Test
    void getLessonById_Success() {
        when(lessonRepository.findById(101L)).thenReturn(Optional.of(lesson1));

        LessonDTO result = lessonService.getLessonById(101L);

        assertNotNull(result);
        assertEquals("Introduction", result.getTitle());
        assertEquals("Welcome to the course", result.getContent());
        assertEquals(30, result.getDurationMinutes());
        assertEquals(1L, result.getCourseId());
    }

    @Test
    void getLessonById_NotFound_ThrowsException() {
        when(lessonRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> lessonService.getLessonById(999L));
        assertEquals("Lesson not found", exception.getMessage());
    }

    @Test
    void createLesson_Success_AutoOrder() {
        LessonDTO request = new LessonDTO();
        request.setTitle("New Lesson");
        request.setContent("New content");
        request.setDurationMinutes(20);
        // orderIndex is null — should auto-assign

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(lessonRepository.countByCourseId(1L)).thenReturn(2);
        when(lessonRepository.save(any(Lesson.class))).thenAnswer(invocation -> {
            Lesson saved = invocation.getArgument(0);
            saved.setId(103L);
            return saved;
        });

        LessonDTO result = lessonService.createLesson(1L, request);

        assertNotNull(result);
        assertEquals("New Lesson", result.getTitle());
        assertEquals(3, result.getOrderIndex()); // auto: count(2) + 1
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void createLesson_WithExplicitOrder() {
        LessonDTO request = new LessonDTO();
        request.setTitle("Explicit Order Lesson");
        request.setContent("Content");
        request.setOrderIndex(5);
        request.setDurationMinutes(15);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        lenient().when(lessonRepository.countByCourseId(1L)).thenReturn(2);
        when(lessonRepository.save(any(Lesson.class))).thenAnswer(invocation -> {
            Lesson saved = invocation.getArgument(0);
            saved.setId(104L);
            return saved;
        });

        LessonDTO result = lessonService.createLesson(1L, request);

        assertEquals(5, result.getOrderIndex()); // explicit order preserved
    }

    @Test
    void updateLesson_Success() {
        LessonDTO request = new LessonDTO();
        request.setTitle("Updated Title");
        request.setContent("Updated content");
        request.setOrderIndex(1);
        request.setDurationMinutes(60);

        when(lessonRepository.findById(101L)).thenReturn(Optional.of(lesson1));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson1);

        LessonDTO result = lessonService.updateLesson(101L, request);

        assertNotNull(result);
        verify(lessonRepository, times(1)).save(any(Lesson.class));
    }

    @Test
    void deleteLesson_CallsRepository() {
        doNothing().when(lessonRepository).deleteById(101L);

        lessonService.deleteLesson(101L);

        verify(lessonRepository, times(1)).deleteById(101L);
    }
}
