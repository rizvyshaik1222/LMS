package com.lms.service;

import com.lms.dto.CourseDTO;
import com.lms.dto.CourseRequest;
import com.lms.entity.Course;
import com.lms.entity.User;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LessonRepository;
import com.lms.repository.UserRepository;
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
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private CourseService courseService;

    private User instructor;
    private Course course;

    @BeforeEach
    void setUp() {
        instructor = new User();
        instructor.setId(99L);
        instructor.setName("Test Instructor");
        instructor.setRole(User.Role.INSTRUCTOR);

        course = new Course();
        course.setId(1L);
        course.setTitle("Test Course");
        course.setDescription("A test course description");
        course.setCategory("Programming");
        course.setThumbnail("thumb.jpg");
        course.setInstructor(instructor);
    }

    @Test
    void getAllCourses_ReturnsDtoList() {
        when(courseRepository.findAll()).thenReturn(Arrays.asList(course));
        lenient().when(lessonRepository.countByCourseId(1L)).thenReturn(5);
        lenient().when(enrollmentRepository.countByCourseId(1L)).thenReturn(3);

        List<CourseDTO> result = courseService.getAllCourses();

        assertEquals(1, result.size());
        assertEquals("Test Course", result.get(0).getTitle());
        assertEquals("Programming", result.get(0).getCategory());
    }

    @Test
    void getCourseById_Success() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(lessonRepository.findByCourseIdOrderByOrderIndexAsc(1L)).thenReturn(List.of());
        lenient().when(lessonRepository.countByCourseId(1L)).thenReturn(0);
        lenient().when(enrollmentRepository.countByCourseId(1L)).thenReturn(0);

        CourseDTO result = courseService.getCourseById(1L);

        assertNotNull(result);
        assertEquals("Test Course", result.getTitle());
        assertEquals(99L, result.getInstructorId());
        assertEquals("Test Instructor", result.getInstructorName());
    }

    @Test
    void getCourseById_NotFound_ThrowsException() {
        when(courseRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> courseService.getCourseById(999L));
        assertEquals("Course not found", exception.getMessage());
    }

    @Test
    void createCourse_Success() {
        CourseRequest request = new CourseRequest();
        request.setTitle("New Course");
        request.setDescription("Description");
        request.setCategory("Science");
        request.setThumbnail("new_thumb.jpg");

        when(userRepository.findById(99L)).thenReturn(Optional.of(instructor));
        when(courseRepository.save(any(Course.class))).thenReturn(course);
        lenient().when(lessonRepository.countByCourseId(any())).thenReturn(0);
        lenient().when(enrollmentRepository.countByCourseId(any())).thenReturn(0);

        CourseDTO result = courseService.createCourse(request, 99L);

        assertNotNull(result);
        verify(courseRepository, times(1)).save(any(Course.class));
    }

    @Test
    void deleteCourse_CallsRepository() {
        doNothing().when(courseRepository).deleteById(1L);

        courseService.deleteCourse(1L);

        verify(courseRepository, times(1)).deleteById(1L);
    }
}
