package com.elearning.elearning.services;

import com.elearning.elearning.entities.*;
import com.elearning.elearning.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

@Service
@Transactional
public class QuizService {
    
    @Autowired
    private QuizRepository quizRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private StudentQuizRepository studentQuizRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public Quiz createQuiz(Quiz quiz) {
        return quizRepository.save(quiz);
    }
    
    public Question addQuestionToQuiz(Long quizId, Question question) {
        Optional<Quiz> quiz = quizRepository.findById(quizId);
        if (quiz.isPresent()) {
            question.setQuiz(quiz.get());
            return questionRepository.save(question);
        }
        throw new RuntimeException("Quiz not found");
    }
    
    public Integer calculateScore(Long quizId, Map<Long, String> studentAnswers) {
        Optional<Quiz> quizOpt = quizRepository.findById(quizId);
        if (quizOpt.isEmpty()) {
            throw new RuntimeException("Quiz not found");
        }
        
        Quiz quiz = quizOpt.get();
        List<Question> questions = questionRepository.findByQuizId(quizId);
        
        int score = 0;
        for (Question question : questions) {
            String studentAnswer = studentAnswers.get(question.getId());
            if (studentAnswer != null && studentAnswer.equals(question.getCorrectAnswer())) {
                score += question.getPoints();
            }
        }
        
        return score;
    }
    
    public StudentQuiz submitQuiz(Long studentId, Long quizId, Map<Long, String> answers) {
        // Vérifier si déjà soumis
        if (studentQuizRepository.existsByStudentIdAndQuizId(studentId, quizId)) {
            throw new RuntimeException("Quiz already submitted");
        }
        
        // Calculer le score
        Integer score = calculateScore(quizId, answers);
        List<Question> questions = questionRepository.findByQuizId(quizId);
        
        // Enregistrer le résultat
        StudentQuiz studentQuiz = new StudentQuiz();
        studentQuiz.setStudent(userRepository.findById(studentId).orElseThrow());
        studentQuiz.setQuiz(quizRepository.findById(quizId).orElseThrow());
        studentQuiz.setScore(score);
        studentQuiz.setTotalQuestions(questions.size());
        
        return studentQuizRepository.save(studentQuiz);
    }
    
    // Pour les questions QCM avec options JSON
    public List<String> parseOptions(String optionsJson) {
        try {
            return objectMapper.readValue(optionsJson, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }
}