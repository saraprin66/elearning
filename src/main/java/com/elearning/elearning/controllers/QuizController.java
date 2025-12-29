package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.QuizSubmissionDTO;
import com.elearning.elearning.entities.Quiz;
import com.elearning.elearning.entities.StudentQuiz;
import com.elearning.elearning.services.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    
    @Autowired
    private QuizService quizService;
    
    @PostMapping("/{quizId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentQuiz> submitQuiz(@PathVariable Long quizId,
                                                  @RequestBody QuizSubmissionDTO submission,
                                                  @RequestParam Long studentId) {
        StudentQuiz result = quizService.submitQuiz(studentId, quizId, submission.getAnswers());
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/{quizId}/score")
    public ResponseEntity<Map<String, Object>> calculateScore(@PathVariable Long quizId,
                                                              @RequestBody Map<Long, String> answers) {
        Integer score = quizService.calculateScore(quizId, answers);
        return ResponseEntity.ok(Map.of(
            "quizId", quizId,
            "score", score,
            "message", "Score calculated successfully"
        ));
    }
}