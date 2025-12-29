package com.elearning.elearning.repositories;

import com.elearning.elearning.entities.Role;
import com.elearning.elearning.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    Optional<User> findByStudentId(String studentId);
    Optional<User> findByTeacherCode(String teacherCode);
    
    List<User> findByRole(Role role);
}