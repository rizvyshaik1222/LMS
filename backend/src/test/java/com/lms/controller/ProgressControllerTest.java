package com.lms.controller;

import com.lms.dto.ProgressDTO;
import com.lms.service.ProgressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.lms.security.JwtUtil;
import com.lms.security.CustomUserDetailsService;

@WebMvcTest(ProgressController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProgressControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private ProgressService progressService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    @Test
    void markComplete_ReturnsOk() throws Exception {
        doNothing().when(progressService).markLessonComplete(1L, 100L, 201L);

        mockMvc.perform(post("/api/progress/complete?studentId=1&courseId=100&lessonId=201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Lesson marked as complete"));
    }

    @Test
    void markComplete_NotEnrolled_ReturnsBadRequest() throws Exception {
        doThrow(new RuntimeException("Not enrolled in this course"))
                .when(progressService).markLessonComplete(1L, 100L, 201L);

        mockMvc.perform(post("/api/progress/complete?studentId=1&courseId=100&lessonId=201"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Not enrolled in this course"));
    }

    @Test
    void getProgress_ReturnsOk() throws Exception {
        ProgressDTO dto = new ProgressDTO();
        dto.setEnrollmentId(50L);
        dto.setCourseId(100L);
        dto.setTotalLessons(10);
        dto.setCompletedLessons(5);
        dto.setProgressPercent(50.0);
        dto.setLessonProgresses(List.of());

        when(progressService.getProgressForCourse(1L, 100L)).thenReturn(dto);

        mockMvc.perform(get("/api/progress/course/100?studentId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progressPercent").value(50.0))
                .andExpect(jsonPath("$.totalLessons").value(10));
    }
}
