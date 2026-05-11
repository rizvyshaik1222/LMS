package com.lms.controller;

import com.lms.dto.EnrollmentDTO;
import com.lms.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.lms.security.JwtUtil;
import com.lms.security.CustomUserDetailsService;

@WebMvcTest(EnrollmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnrollmentControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private EnrollmentService enrollmentService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    @Test
    void enroll_ReturnsOk() throws Exception {
        EnrollmentDTO dto = new EnrollmentDTO();
        dto.setId(1L);
        dto.setStudentId(1L);
        dto.setCourseId(100L);
        dto.setCourseTitle("Java 101");

        when(enrollmentService.enroll(1L, 100L)).thenReturn(dto);

        mockMvc.perform(post("/api/enrollments?studentId=1&courseId=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseTitle").value("Java 101"));
    }

    @Test
    void enroll_AlreadyEnrolled_ReturnsBadRequest() throws Exception {
        when(enrollmentService.enroll(1L, 100L))
                .thenThrow(new RuntimeException("Already enrolled in this course"));

        mockMvc.perform(post("/api/enrollments?studentId=1&courseId=100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Already enrolled in this course"));
    }

    @Test
    void getStudentEnrollments_ReturnsOk() throws Exception {
        when(enrollmentService.getStudentEnrollments(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/enrollments/student/1"))
                .andExpect(status().isOk());
    }

    @Test
    void isEnrolled_ReturnsOk() throws Exception {
        when(enrollmentService.isEnrolled(1L, 100L)).thenReturn(true);

        mockMvc.perform(get("/api/enrollments/check?studentId=1&courseId=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolled").value(true));
    }
}
