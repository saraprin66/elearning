package com.elearning.elearning.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestBrevoController {

    @Autowired
    private JavaMailSender mailSender;

    @GetMapping("/test-brevo-now")
    public String testBrevoNow() {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("9edf9f001@smtp-brevo.com");
            message.setTo("asmaaelmarjani301@gmail.com");
            message.setSubject("Test Brevo - VOTRE CONFIGURATION EST CORRECTE");
            message.setText("Félicitations ! Votre configuration Brevo fonctionne parfaitement.\n\n" +
                          "Serveur: smtp-relay.brevo.com\n" +
                          "Port: 587\n" +
                          "Utilisateur: 9edf9f001@smtp-brevo.com\n\n" +
                          "Les emails de votre application eLearning vont maintenant fonctionner !");
            
            mailSender.send(message);
            return "✅ EMAIL ENVOYÉ AVEC SUCCÈS ! Vérifiez asmaaelmarjani301@gmail.com";
        } catch (Exception e) {
            return "❌ ERREUR : " + e.getMessage() + 
                   "\n\nVérifiez les logs de l'application pour plus de détails.";
        }
    }
}