package com.elearning.elearning.config;

import com.elearning.elearning.entities.*;
import com.elearning.elearning.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    public CommandLineRunner initDatabase(UserRepository userRepository,
                                         PasswordEncoder passwordEncoder) {
        return args -> {
            // Créer l'administrateur par défaut
            if (!userRepository.findByEmail("admin@elearning.com").isPresent()) {
                User admin = new User();
                admin.setEmail("admin@elearning.com");
                admin.setPassword(passwordEncoder.encode("Admin123"));
                admin.setFirstName("Admin");
                admin.setLastName("System");
                admin.setRole(Role.ADMIN);
                admin.setPhoneNumber("+212600000000");
                admin.setActive(true);
                admin.setEmailVerified(true);
                admin.setMustChangePassword(false);
                admin.setCreatedBy("SYSTEM");
                admin.setCreatedAt(LocalDateTime.now());
                admin.setUpdatedAt(LocalDateTime.now());

                userRepository.save(admin);
                System.out.println("✅ Administrateur créé : admin@elearning.com / Admin123");
            }

            // Créer un enseignant test
            if (!userRepository.findByEmail("teacher@elearning.com").isPresent()) {
                User teacher = new User();
                teacher.setEmail("teacher@elearning.com");
                teacher.setPassword(passwordEncoder.encode("Teacher123"));
                teacher.setFirstName("Mohamed");
                teacher.setLastName("Teacher");
                teacher.setRole(Role.TEACHER);
                teacher.setPhoneNumber("+212611111111");
                teacher.setSpecialization("Informatique");
                teacher.setActive(true);
                teacher.setEmailVerified(true);
                teacher.setMustChangePassword(true);
                teacher.setCreatedBy("SYSTEM");
                teacher.setCreatedAt(LocalDateTime.now());
                teacher.setUpdatedAt(LocalDateTime.now());
                teacher.setTeacherCode("ENS20240001");

                userRepository.save(teacher);
                System.out.println("✅ Enseignant test créé : teacher@elearning.com / Teacher123");
            }

            // Créer un étudiant test (ACTIVÉ DIRECTEMENT)
            if (!userRepository.findByEmail("student@elearning.com").isPresent()) {
                User student = new User();
                student.setEmail("student@elearning.com");
                student.setPassword(passwordEncoder.encode("Student123"));
                student.setFirstName("Ali");
                student.setLastName("Student");
                student.setRole(Role.STUDENT);
                student.setPhoneNumber("+212622222222");
                student.setAcademicYear("2024-2025");
                student.setActive(true);
                student.setEmailVerified(true);  // ← IMPORTANT: Directement vérifié
                student.setMustChangePassword(false);
                student.setCreatedBy("SYSTEM");
                student.setCreatedAt(LocalDateTime.now());
                student.setUpdatedAt(LocalDateTime.now());
                student.setStudentId("ETU20240001");

                userRepository.save(student);
                System.out.println("✅ Étudiant test créé : student@elearning.com / Student123");
            }

            long userCount = userRepository.count();
            System.out.println("✅ Base de données initialisée avec " + userCount + " utilisateur(s)");
        };
    }
}