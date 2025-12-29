package com.elearning.elearning.repositories;

import com.elearning.elearning.entities.StudentQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentQuizRepository extends JpaRepository<StudentQuiz, Long> {
    List<StudentQuiz> findByStudentId(Long studentId);
    Optional<StudentQuiz> findByStudentIdAndQuizId(Long studentId, Long quizId);
    boolean existsByStudentIdAndQuizId(Long studentId, Long quizId);
}