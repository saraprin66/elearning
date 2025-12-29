package com.elearning.elearning.dto;

import java.util.Map;

public class QuizSubmissionDTO {
    private Long quizId;
    private Map<Long, String> answers;
    
    public QuizSubmissionDTO() {}
    
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    
    public Map<Long, String> getAnswers() { return answers; }
    public void setAnswers(Map<Long, String> answers) { this.answers = answers; }
}