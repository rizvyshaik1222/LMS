package com.lms.service;

import com.lms.dto.QuestionDTO;
import com.lms.dto.QuizDTO;
import com.lms.dto.QuizResult;
import com.lms.dto.QuizSubmission;
import com.lms.entity.Course;
import com.lms.entity.Question;
import com.lms.entity.Quiz;
import com.lms.entity.User;
import com.lms.repository.CourseRepository;
import com.lms.repository.QuestionRepository;
import com.lms.repository.QuizRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock private QuizRepository quizRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private CourseRepository courseRepository;
    @InjectMocks private QuizService quizService;

    private Course course;
    private Quiz quiz;
    private Question q1;
    private Question q2;

    @BeforeEach
    void setUp() {
        User instructor = new User();
        instructor.setId(10L);
        instructor.setName("Instructor");

        course = new Course();
        course.setId(1L);
        course.setTitle("Java 101");
        course.setInstructor(instructor);

        quiz = new Quiz();
        quiz.setId(100L);
        quiz.setTitle("Final Quiz");
        quiz.setCourse(course);

        q1 = new Question();
        q1.setId(201L);
        q1.setText("What is Java?");
        q1.setOptionA("Language");
        q1.setOptionB("Coffee");
        q1.setOptionC("Island");
        q1.setOptionD("All of above");
        q1.setCorrectAnswer("A");
        q1.setQuiz(quiz);

        q2 = new Question();
        q2.setId(202L);
        q2.setText("What is JVM?");
        q2.setOptionA("Java Virtual Machine");
        q2.setOptionB("Java Version Manager");
        q2.setOptionC("Java Visual Monitor");
        q2.setOptionD("None");
        q2.setCorrectAnswer("A");
        q2.setQuiz(quiz);

        quiz.setQuestions(Arrays.asList(q1, q2));
    }

    @Test
    void getQuizzesByCourse_ReturnsList() {
        when(quizRepository.findByCourseId(1L)).thenReturn(List.of(quiz));

        List<QuizDTO> result = quizService.getQuizzesByCourse(1L);

        assertEquals(1, result.size());
        assertEquals("Final Quiz", result.get(0).getTitle());
        assertEquals(2, result.get(0).getQuestions().size());
    }

    @Test
    void getQuizById_Success() {
        when(quizRepository.findById(100L)).thenReturn(Optional.of(quiz));

        QuizDTO result = quizService.getQuizById(100L);

        assertNotNull(result);
        assertEquals("Final Quiz", result.getTitle());
        assertEquals(1L, result.getCourseId());
        assertEquals(2, result.getQuestions().size());
        assertEquals("A", result.getQuestions().get(0).getCorrectAnswer());
    }

    @Test
    void getQuizById_NotFound_ThrowsException() {
        when(quizRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> quizService.getQuizById(999L));
    }

    @Test
    void getQuizForStudent_HidesCorrectAnswers() {
        when(quizRepository.findById(100L)).thenReturn(Optional.of(quiz));

        QuizDTO result = quizService.getQuizForStudent(100L);

        assertNotNull(result);
        assertEquals(2, result.getQuestions().size());
        for (QuestionDTO qDto : result.getQuestions()) {
            assertNull(qDto.getCorrectAnswer(), "Correct answer should be hidden for students");
        }
    }

    @Test
    void createQuiz_WithQuestions() {
        QuestionDTO qDto = new QuestionDTO();
        qDto.setText("Test Q");
        qDto.setOptionA("A"); qDto.setOptionB("B");
        qDto.setOptionC("C"); qDto.setOptionD("D");
        qDto.setCorrectAnswer("A");

        QuizDTO request = new QuizDTO();
        request.setTitle("New Quiz");
        request.setQuestions(List.of(qDto));

        Quiz savedQuiz = new Quiz();
        savedQuiz.setId(200L);
        savedQuiz.setTitle("New Quiz");
        savedQuiz.setCourse(course);
        savedQuiz.setQuestions(new ArrayList<>());

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);
        when(questionRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        QuizDTO result = quizService.createQuiz(1L, request);

        assertNotNull(result);
        assertEquals("New Quiz", result.getTitle());
        verify(questionRepository, times(1)).saveAll(anyList());
    }

    @Test
    void createQuiz_WithoutQuestions() {
        QuizDTO request = new QuizDTO();
        request.setTitle("Empty Quiz");
        request.setQuestions(null);

        Quiz savedQuiz = new Quiz();
        savedQuiz.setId(300L);
        savedQuiz.setTitle("Empty Quiz");
        savedQuiz.setCourse(course);
        savedQuiz.setQuestions(null);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(quizRepository.save(any(Quiz.class))).thenReturn(savedQuiz);

        QuizDTO result = quizService.createQuiz(1L, request);

        assertNotNull(result);
        verify(questionRepository, never()).saveAll(anyList());
    }

    @Test
    void submitQuiz_AllCorrect() {
        when(questionRepository.findByQuizId(100L)).thenReturn(List.of(q1, q2));

        QuizSubmission submission = new QuizSubmission();
        Map<Long, String> answers = new HashMap<>();
        answers.put(201L, "A");
        answers.put(202L, "A");
        submission.setAnswers(answers);

        QuizResult result = quizService.submitQuiz(100L, submission);

        assertEquals(2, result.getTotalQuestions());
        assertEquals(2, result.getCorrectAnswers());
        assertEquals(100.0, result.getScorePercent());
        assertTrue(result.getQuestionResults().get(201L));
        assertTrue(result.getQuestionResults().get(202L));
    }

    @Test
    void submitQuiz_PartialCorrect() {
        when(questionRepository.findByQuizId(100L)).thenReturn(List.of(q1, q2));

        QuizSubmission submission = new QuizSubmission();
        Map<Long, String> answers = new HashMap<>();
        answers.put(201L, "A");
        answers.put(202L, "B"); // wrong
        submission.setAnswers(answers);

        QuizResult result = quizService.submitQuiz(100L, submission);

        assertEquals(2, result.getTotalQuestions());
        assertEquals(1, result.getCorrectAnswers());
        assertEquals(50.0, result.getScorePercent());
        assertTrue(result.getQuestionResults().get(201L));
        assertFalse(result.getQuestionResults().get(202L));
    }

    @Test
    void submitQuiz_EmptyQuiz_ZeroPercent() {
        when(questionRepository.findByQuizId(999L)).thenReturn(List.of());

        QuizSubmission submission = new QuizSubmission();
        submission.setAnswers(new HashMap<>());

        QuizResult result = quizService.submitQuiz(999L, submission);

        assertEquals(0, result.getTotalQuestions());
        assertEquals(0, result.getCorrectAnswers());
        assertEquals(0.0, result.getScorePercent());
    }
}
