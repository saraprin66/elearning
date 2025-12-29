package com.elearning.elearning.repositories;

import com.elearning.elearning.entities.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByChapterId(Long chapterId);
    boolean existsByChapterId(Long chapterId);
}