package com.lms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.dto.CourseDTO;
import com.lms.dto.CourseRequest;
import com.lms.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.lms.security.JwtUtil;
import com.lms.security.CustomUserDetailsService;

@WebMvcTest(CourseController.class)
@AutoConfigureMockMvc(addFilters = false)
class CourseControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private CourseService courseService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private CourseDTO createMockCourseDTO() {
        CourseDTO dto = new CourseDTO();
        dto.setId(1L);
        dto.setTitle("Java 101");
        dto.setCategory("Programming");
        dto.setInstructorId(10L);
        dto.setInstructorName("Instructor");
        return dto;
    }

    @Test
    void getAllCourses_ReturnsOk() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(createMockCourseDTO()));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java 101"));
    }

    @Test
    void getCourseById_ReturnsOk() throws Exception {
        when(courseService.getCourseById(1L)).thenReturn(createMockCourseDTO());

        mockMvc.perform(get("/api/courses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java 101"));
    }

    @Test
    void createCourse_ReturnsOk() throws Exception {
        CourseRequest req = new CourseRequest();
        req.setTitle("New Course");
        req.setDescription("Desc");
        req.setCategory("Science");

        when(courseService.createCourse(any(CourseRequest.class), eq(1L)))
                .thenReturn(createMockCourseDTO());

        mockMvc.perform(post("/api/courses?instructorId=1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteCourse_ReturnsOk() throws Exception {
        doNothing().when(courseService).deleteCourse(1L);

        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isOk());
        verify(courseService, times(1)).deleteCourse(1L);
    }
}
