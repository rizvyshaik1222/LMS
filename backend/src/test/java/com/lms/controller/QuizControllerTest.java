package com.lms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.dto.*;
import com.lms.service.QuizService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.lms.security.JwtUtil;
import com.lms.security.CustomUserDetailsService;

@WebMvcTest(QuizController.class)
@AutoConfigureMockMvc(addFilters = false)
class QuizControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private QuizService quizService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private QuizDTO createMockQuizDTO() {
        QuizDTO dto = new QuizDTO();
        dto.setId(1L);
        dto.setTitle("Final Quiz");
        dto.setCourseId(100L);
        dto.setQuestions(List.of());
        return dto;
    }

    @Test
    void getQuizzesByCourse_ReturnsOk() throws Exception {
        when(quizService.getQuizzesByCourse(100L)).thenReturn(List.of(createMockQuizDTO()));

        mockMvc.perform(get("/api/quizzes/course/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Final Quiz"));
    }

    @Test
    void getQuiz_ReturnsOk() throws Exception {
        when(quizService.getQuizById(1L)).thenReturn(createMockQuizDTO());

        mockMvc.perform(get("/api/quizzes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Final Quiz"));
    }

    @Test
    void getQuizForStudent_ReturnsOk() throws Exception {
        when(quizService.getQuizForStudent(1L)).thenReturn(createMockQuizDTO());

        mockMvc.perform(get("/api/quizzes/1/student"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Final Quiz"));
    }

    @Test
    void createQuiz_ReturnsOk() throws Exception {
        QuizDTO req = new QuizDTO();
        req.setTitle("New Quiz");

        when(quizService.createQuiz(eq(100L), any(QuizDTO.class))).thenReturn(createMockQuizDTO());

        mockMvc.perform(post("/api/quizzes/course/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void submitQuiz_ReturnsOk() throws Exception {
        QuizResult result = new QuizResult();
        result.setTotalQuestions(2);
        result.setCorrectAnswers(1);
        result.setScorePercent(50.0);
        result.setQuestionResults(Map.of(1L, true, 2L, false));

        when(quizService.submitQuiz(eq(1L), any(QuizSubmission.class))).thenReturn(result);

        QuizSubmission submission = new QuizSubmission();
        Map<Long, String> answers = new HashMap<>();
        answers.put(1L, "A");
        answers.put(2L, "B");
        submission.setAnswers(answers);

        mockMvc.perform(post("/api/quizzes/1/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submission)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scorePercent").value(50.0))
                .andExpect(jsonPath("$.totalQuestions").value(2));
    }
}
