package com.lms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.dto.LessonDTO;
import com.lms.service.LessonService;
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

@WebMvcTest(LessonController.class)
@AutoConfigureMockMvc(addFilters = false)
class LessonControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private LessonService lessonService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private LessonDTO createMockLessonDTO() {
        LessonDTO dto = new LessonDTO();
        dto.setId(1L);
        dto.setTitle("Intro Lesson");
        dto.setContent("Content here");
        dto.setOrderIndex(1);
        dto.setDurationMinutes(30);
        dto.setCourseId(100L);
        return dto;
    }

    @Test
    void getLessonsByCourse_ReturnsOk() throws Exception {
        when(lessonService.getLessonsByCourse(100L)).thenReturn(List.of(createMockLessonDTO()));

        mockMvc.perform(get("/api/lessons/course/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Intro Lesson"));
    }

    @Test
    void createLesson_ReturnsOk() throws Exception {
        LessonDTO req = new LessonDTO();
        req.setTitle("New Lesson");
        req.setContent("New content");
        req.setDurationMinutes(20);

        when(lessonService.createLesson(eq(100L), any(LessonDTO.class)))
                .thenReturn(createMockLessonDTO());

        mockMvc.perform(post("/api/lessons/course/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void updateLesson_ReturnsOk() throws Exception {
        LessonDTO req = new LessonDTO();
        req.setTitle("Updated");
        req.setContent("Updated content");

        when(lessonService.updateLesson(eq(1L), any(LessonDTO.class)))
                .thenReturn(createMockLessonDTO());

        mockMvc.perform(put("/api/lessons/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteLesson_ReturnsOk() throws Exception {
        doNothing().when(lessonService).deleteLesson(1L);

        mockMvc.perform(delete("/api/lessons/1"))
                .andExpect(status().isOk());
        verify(lessonService).deleteLesson(1L);
    }
}
