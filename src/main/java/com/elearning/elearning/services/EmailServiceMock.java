package com.elearning.elearning.services;


import com.elearning.elearning.entities.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("dev") // Utilisé seulement en développement
public class EmailServiceMock {
    
    private static final Logger log = LoggerFactory.getLogger(EmailServiceMock.class);
    
    public void sendTeacherCredentials(User teacher, String tempPassword) {
        log.info("\n" +
            "═══════════════════════════════════════════════════════\n" +
            "📧 EMAIL SIMULÉ (EN DÉVELOPPEMENT)\n" +
            "═══════════════════════════════════════════════════════\n" +
            "À      : " + teacher.getEmail() + "\n" +
            "Sujet  : Votre compte enseignant eLearning\n" +
            "─────────────── IDENTIFIANTS ───────────────\n" +
            "Email  : " + teacher.getEmail() + "\n" +
            "Mot de passe : " + tempPassword + "\n" +
            "Code enseignant : " + teacher.getTeacherCode() + "\n" +
            "─────────────── INSTRUCTIONS ───────────────\n" +
            "1. Allez sur : http://localhost:8080/auth/login\n" +
            "2. Connectez-vous avec les identifiants ci-dessus\n" +
            "3. Changez votre mot de passe immédiatement\n" +
            "═══════════════════════════════════════════════════════\n");
    }
    
    public void sendVerificationEmail(User user) {
        log.info("\n" +
            "═══════════════════════════════════════════════════════\n" +
            "📧 EMAIL DE VÉRIFICATION SIMULÉ\n" +
            "═══════════════════════════════════════════════════════\n" +
            "À      : " + user.getEmail() + "\n" +
            "Sujet  : Vérification de votre compte eLearning\n" +
            "Lien de vérification (simulé)\n" +
            "═══════════════════════════════════════════════════════\n");
    }
}