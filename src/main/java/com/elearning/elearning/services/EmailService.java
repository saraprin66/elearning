package com.elearning.elearning.services;

import com.elearning.elearning.config.EmailConfig;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.entities.VerificationToken;
import com.elearning.elearning.repositories.VerificationTokenRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class EmailService {
    
    private final JavaMailSender mailSender;
    private final VerificationTokenRepository tokenRepository;
    private final EmailConfig emailConfig;
    private final TemplateEngine templateEngine;
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    
    public EmailService(JavaMailSender mailSender, 
                       VerificationTokenRepository tokenRepository,
                       EmailConfig emailConfig,
                       TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.tokenRepository = tokenRepository;
        this.emailConfig = emailConfig;
        this.templateEngine = templateEngine;
    }
    
    // === TEST BREVO ===
    public void sendTestEmail(String toEmail) {
        if (!emailConfig.isEnabled()) {
            log.info("📧 Email désactivé - Simulation pour: {}", toEmail);
            return;
        }
        
        try {
            log.info("🔧 Test Brevo - Envoi à : {}", toEmail);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // Configuration Brevo optimisée
            helper.setFrom(new InternetAddress(emailConfig.getFrom(), "eLearning Platform"));
            helper.setTo(toEmail);
            helper.setSubject("✅ Test Brevo SMTP - eLearning");
            
            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Test Brevo</title>
                    <style>
                        body { font-family: 'Arial', sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); 
                                 color: white; padding: 30px; text-align: center; border-radius: 10px; }
                        .content { margin-top: 20px; padding: 20px; background: #f8f9fa; border-radius: 5px; }
                        .footer { margin-top: 20px; text-align: center; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>✅ Test Brevo Réussi !</h1>
                            <p>Votre configuration SMTP fonctionne correctement.</p>
                        </div>
                        
                        <div class="content">
                            <h3>📋 Détails de l'envoi :</h3>
                            <ul>
                                <li><strong>De :</strong> %s</li>
                                <li><strong>À :</strong> %s</li>
                                <li><strong>Serveur :</strong> smtp-relay.brevo.com</li>
                                <li><strong>Date :</strong> %s</li>
                            </ul>
                        </div>
                        
                        <div class="footer">
                            <p>Plateforme eLearning - Test de configuration email</p>
                            <p>Ceci est un email automatique, merci de ne pas y répondre.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(emailConfig.getFrom(), toEmail, java.time.LocalDateTime.now());
            
            helper.setText(htmlContent, true);
            
            // En-têtes pour améliorer la délivrabilité Brevo
            message.setHeader("X-Brevo-Category", "SMTP_TEST");
            message.setHeader("X-Priority", "1");
            message.setHeader("Importance", "High");
            
            mailSender.send(message);
            log.info("✅✅✅ EMAIL TEST ENVOYÉ AVEC SUCCÈS VIA BREVO !");
            
        } catch (MessagingException | UnsupportedEncodingException e) {
            log.error("❌❌❌ ERREUR BREVO : {}", e.getMessage());
            log.error("Stack trace :", e);
        }
    }
    
    public void sendVerificationEmail(User user) {
        if (!emailConfig.isEnabled()) {
            logSimulatedEmail("Vérification", user.getEmail(), 
                "Lien de vérification : " + emailConfig.getWebsiteUrl() + "/auth/verify-email?token=SIMULATED_TOKEN");
            return;
        }
        
        try {
            VerificationToken token = tokenRepository.findByUserAndTokenType(
                    user, VerificationToken.TokenType.EMAIL_VERIFICATION)
                .orElseThrow(() -> new RuntimeException("Token non trouvé"));
            
            String verificationUrl = emailConfig.getWebsiteUrl() + "/auth/verify-email?token=" + token.getToken();
            
            Context context = new Context(Locale.FRENCH);
            context.setVariable("user", user);
            context.setVariable("verificationUrl", verificationUrl);
            context.setVariable("websiteUrl", emailConfig.getWebsiteUrl());
            
            String htmlContent = templateEngine.process("email/verification-email", context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // Utilisation du nom d'affichage pour Brevo
            helper.setFrom(new InternetAddress(emailConfig.getFrom(), "eLearning Platform"));
            helper.setTo(user.getEmail());
            helper.setSubject("Vérification de votre compte eLearning");
            helper.setText(htmlContent, true);
            
            // En-têtes Brevo
            message.setHeader("X-Brevo-Category", "EMAIL_VERIFICATION");
            message.setHeader("List-Unsubscribe", "<" + emailConfig.getWebsiteUrl() + "/unsubscribe>");
            
            mailSender.send(message);
            log.info("✅ Email de vérification envoyé à: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de l'email de vérification: {}", e.getMessage());
            logSimulatedEmail("Vérification", user.getEmail(), 
                "Erreur d'envoi d'email. Token disponible dans la console.");
        }
    }
    
    // Méthode avec 2 paramètres (compatibilité)
    public void sendTeacherCredentials(User teacher, String tempPassword) {
        // Récupérer le token d'activation pour ce professeur
        VerificationToken token = tokenRepository.findByUserAndTokenType(
                teacher, VerificationToken.TokenType.TEACHER_INVITATION)
            .orElseThrow(() -> new RuntimeException("Token d'activation non trouvé pour l'enseignant: " + teacher.getEmail()));
        
        String activationLink = emailConfig.getWebsiteUrl() + "/auth/activate-teacher?token=" + token.getToken();
        
        // Appeler la méthode interne avec tous les paramètres
        sendTeacherCredentialsInternal(
            teacher.getEmail(),
            teacher.getFullName(),
            tempPassword,
            teacher.getTeacherCode(),
            activationLink,
            token.getExpiryDate()
        );
    }

    // Méthode avec 6 paramètres (nouvelle)
    public void sendTeacherCredentials(String email, String fullName, String tempPassword,
                                       String teacherCode, String activationLink, LocalDateTime expiryDate) {
        sendTeacherCredentialsInternal(email, fullName, tempPassword, teacherCode, activationLink, expiryDate);
    }

    // Méthode interne privée qui fait le vrai travail
    private void sendTeacherCredentialsInternal(String email, String fullName, String tempPassword,
                                                String teacherCode, String activationLink, LocalDateTime expiryDate) {
        if (!emailConfig.isEnabled()) {
            logSimulatedTeacherCredentials(email, fullName, tempPassword, teacherCode, activationLink, expiryDate);
            return;
        }

        try {
            Context context = new Context(Locale.FRENCH);
            context.setVariable("email", email);
            context.setVariable("fullName", fullName);
            context.setVariable("tempPassword", tempPassword);
            context.setVariable("teacherCode", teacherCode);
            context.setVariable("activationLink", activationLink);
            context.setVariable("expiryDate", expiryDate);
            context.setVariable("websiteUrl", emailConfig.getWebsiteUrl());
            context.setVariable("loginUrl", emailConfig.getWebsiteUrl() + "/auth/login");

            String htmlContent = templateEngine.process("email/teacher-credentials", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(new InternetAddress(emailConfig.getFrom(), "eLearning Platform"));
            helper.setTo(email);
            helper.setSubject("🔐 Vos identifiants enseignant eLearning - " + teacherCode);
            helper.setText(htmlContent, true);

            // En-têtes pour améliorer la délivrabilité Brevo
            message.setHeader("X-Brevo-Category", "TEACHER_CREDENTIALS");
            message.setHeader("X-Priority", "1");
            message.setHeader("X-MSMail-Priority", "High");
            message.setHeader("Importance", "High");
            message.setHeader("Precedence", "bulk");

            mailSender.send(message);
            log.info("✅ Identifiants enseignant envoyés à: {}", email);

        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi des identifiants enseignant: {}", e.getMessage());
            logSimulatedTeacherCredentials(email, fullName, tempPassword, teacherCode, activationLink, expiryDate);
        }
    }

    // Méthode de log pour la simulation (nouvelle signature)
    private void logSimulatedTeacherCredentials(String email, String fullName, String tempPassword,
                                                String teacherCode, String activationLink, LocalDateTime expiryDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String expiryDateStr = expiryDate.format(formatter);

        log.info("\n📧 IDENTIFIANTS ENSEIGNANT SIMULÉS\nÀ: {}\nEmail: {}\nMot de passe: {}\nCode enseignant: {}\nLien d'activation: {}\nValide jusqu'au: {}",
                fullName, email, tempPassword, teacherCode, activationLink, expiryDateStr);
    }

    // Méthode pour envoyer un email de réinitialisation de mot de passe
    public void sendPasswordResetEmail(User user, String resetToken) {
        if (!emailConfig.isEnabled()) {
            log.info("📧 Email de réinitialisation désactivé - Simulation pour: {}", user.getEmail());
            return;
        }
        
        try {
            String resetUrl = emailConfig.getWebsiteUrl() + "/auth/reset-password?token=" + resetToken;
            
            Context context = new Context(Locale.FRENCH);
            context.setVariable("user", user);
            context.setVariable("resetUrl", resetUrl);
            context.setVariable("websiteUrl", emailConfig.getWebsiteUrl());
            
            String htmlContent = templateEngine.process("email/password-reset", context);
            
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(new InternetAddress(emailConfig.getFrom(), "eLearning Platform"));
            helper.setTo(user.getEmail());
            helper.setSubject("Réinitialisation de votre mot de passe eLearning");
            helper.setText(htmlContent, true);
            
            message.setHeader("X-Brevo-Category", "PASSWORD_RESET");
            
            mailSender.send(message);
            log.info("✅ Email de réinitialisation envoyé à: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de l'email de réinitialisation: {}", e.getMessage());
        }
    }
    
    private void logSimulatedEmail(String type, String to, String message) {
        log.info("\n📧 EMAIL SIMULÉ ({})\nÀ: {}\nMessage: {}", type, to, message);
    }

    // Ancienne méthode de log pour la simulation (avec 2 paramètres) - à supprimer si non utilisée
    private void logSimulatedTeacherCredentials(User teacher, String tempPassword) {
        log.info("\n📧 IDENTIFIANTS ENSEIGNANT SIMULÉS\nÀ: {}\nEmail: {}\nMot de passe: {}\nCode enseignant: {}", 
                teacher.getFullName(), teacher.getEmail(), tempPassword, teacher.getTeacherCode());
    }
}