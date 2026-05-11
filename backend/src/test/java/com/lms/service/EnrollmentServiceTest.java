package com.lms.service;

import com.lms.dto.EnrollmentDTO;
import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.User;
import com.lms.repository.*;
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
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private ProgressRepository progressRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private User student;
    private User instructor;
    private Course course;
    private Enrollment enrollment;

    @BeforeEach
    void setUp() {
        instructor = new User();
        instructor.setId(10L);
        instructor.setName("Instructor");
        instructor.setRole(User.Role.INSTRUCTOR);

        student = new User();
        student.setId(1L);
        student.setName("Test Student");
        student.setRole(User.Role.STUDENT);

        course = new Course();
        course.setId(100L);
        course.setTitle("Java 101");
        course.setInstructor(instructor);

        enrollment = new Enrollment();
        enrollment.setId(50L);
        enrollment.setStudent(student);
        enrollment.setCourse(course);
    }

    @Test
    void enroll_Success() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 100L)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(100L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(enrollment);
        lenient().when(lessonRepository.countByCourseId(100L)).thenReturn(5);
        lenient().when(progressRepository.countByEnrollmentIdAndCompletedTrue(50L)).thenReturn(0);

        EnrollmentDTO result = enrollmentService.enroll(1L, 100L);

        assertNotNull(result);
        assertEquals(1L, result.getStudentId());
        assertEquals(100L, result.getCourseId());
        assertEquals("Java 101", result.getCourseTitle());
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void enroll_AlreadyEnrolled_ThrowsException() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 100L)).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> enrollmentService.enroll(1L, 100L));
        assertEquals("Already enrolled in this course", exception.getMessage());
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void enroll_StudentNotFound_ThrowsException() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(999L, 100L)).thenReturn(false);
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> enrollmentService.enroll(999L, 100L));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void getStudentEnrollments_ReturnsList() {
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment));
        lenient().when(lessonRepository.countByCourseId(100L)).thenReturn(10);
        lenient().when(progressRepository.countByEnrollmentIdAndCompletedTrue(50L)).thenReturn(3);

        List<EnrollmentDTO> result = enrollmentService.getStudentEnrollments(1L);

        assertEquals(1, result.size());
        assertEquals("Test Student", result.get(0).getStudentName());
        assertEquals("Java 101", result.get(0).getCourseTitle());
    }

    @Test
    void isEnrolled_ReturnsTrue() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 100L)).thenReturn(true);

        assertTrue(enrollmentService.isEnrolled(1L, 100L));
    }

    @Test
    void isEnrolled_ReturnsFalse() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 200L)).thenReturn(false);

        assertFalse(enrollmentService.isEnrolled(1L, 200L));
    }
}
