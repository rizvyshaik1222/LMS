package com.lms.service;

import com.lms.dto.ProgressDTO;
import com.lms.entity.*;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LessonRepository;
import com.lms.repository.ProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock private ProgressRepository progressRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private LessonRepository lessonRepository;
    @InjectMocks private ProgressService progressService;

    private User student;
    private Course course;
    private Enrollment enrollment;
    private Lesson lesson1;
    private Lesson lesson2;

    @BeforeEach
    void setUp() {
        User instructor = new User();
        instructor.setId(10L);
        instructor.setName("Instructor");

        student = new User();
        student.setId(1L);
        student.setName("Student");

        course = new Course();
        course.setId(100L);
        course.setTitle("Test Course");
        course.setInstructor(instructor);

        enrollment = new Enrollment();
        enrollment.setId(50L);
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        lesson1 = new Lesson();
        lesson1.setId(201L);
        lesson1.setTitle("Lesson 1");
        lesson1.setCourse(course);

        lesson2 = new Lesson();
        lesson2.setId(202L);
        lesson2.setTitle("Lesson 2");
        lesson2.setCourse(course);
    }

    @Test
    void markLessonComplete_NewProgress() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 100L)).thenReturn(Optional.of(enrollment));
        when(progressRepository.findByEnrollmentIdAndLessonId(50L, 201L)).thenReturn(Optional.empty());
        when(lessonRepository.findById(201L)).thenReturn(Optional.of(lesson1));
        when(progressRepository.save(any(Progress.class))).thenAnswer(inv -> inv.getArgument(0));

        progressService.markLessonComplete(1L, 100L, 201L);

        verify(progressRepository, times(1)).save(argThat(p -> p.getCompleted() && p.getCompletedAt() != null));
    }

    @Test
    void markLessonComplete_ExistingProgress() {
        Progress existing = new Progress();
        existing.setId(300L);
        existing.setEnrollment(enrollment);
        existing.setLesson(lesson1);
        existing.setCompleted(false);

        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 100L)).thenReturn(Optional.of(enrollment));
        when(progressRepository.findByEnrollmentIdAndLessonId(50L, 201L)).thenReturn(Optional.of(existing));
        when(progressRepository.save(any(Progress.class))).thenAnswer(inv -> inv.getArgument(0));

        progressService.markLessonComplete(1L, 100L, 201L);

        verify(progressRepository, times(1)).save(argThat(p -> p.getId().equals(300L) && p.getCompleted()));
    }

    @Test
    void markLessonComplete_NotEnrolled_ThrowsException() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 100L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> progressService.markLessonComplete(1L, 100L, 201L));
        assertEquals("Not enrolled in this course", ex.getMessage());
        verify(progressRepository, never()).save(any());
    }

    @Test
    void getProgressForCourse_Success() {
        Progress completed = new Progress();
        completed.setId(300L);
        completed.setEnrollment(enrollment);
        completed.setLesson(lesson1);
        completed.setCompleted(true);

        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 100L)).thenReturn(Optional.of(enrollment));
        when(lessonRepository.findByCourseIdOrderByOrderIndexAsc(100L)).thenReturn(List.of(lesson1, lesson2));
        when(progressRepository.findByEnrollmentId(50L)).thenReturn(List.of(completed));

        ProgressDTO result = progressService.getProgressForCourse(1L, 100L);

        assertEquals(2, result.getTotalLessons());
        assertEquals(1, result.getCompletedLessons());
        assertEquals(50.0, result.getProgressPercent());
        assertTrue(result.getLessonProgresses().get(0).isCompleted());
        assertFalse(result.getLessonProgresses().get(1).isCompleted());
    }

    @Test
    void getProgressForCourse_NoLessons_ZeroPercent() {
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 100L)).thenReturn(Optional.of(enrollment));
        when(lessonRepository.findByCourseIdOrderByOrderIndexAsc(100L)).thenReturn(List.of());
        when(progressRepository.findByEnrollmentId(50L)).thenReturn(List.of());

        ProgressDTO result = progressService.getProgressForCourse(1L, 100L);

        assertEquals(0, result.getTotalLessons());
        assertEquals(0.0, result.getProgressPercent());
    }
}
