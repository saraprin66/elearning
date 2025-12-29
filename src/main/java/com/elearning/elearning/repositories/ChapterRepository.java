package com.elearning.elearning.repositories;

import com.elearning.elearning.entities.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByModuleIdOrderByOrderIndex(Long moduleId);
}