package com.elearning.elearning.controllers;

import com.elearning.elearning.services.EmailService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class TestEmailController {
    
    private final EmailService emailService;
    
    public TestEmailController(EmailService emailService) {
        this.emailService = emailService;
    }
    
    @GetMapping("/admin/test-brevo")
    @ResponseBody
    @PreAuthorize("hasRole('ADMIN')")
    public String testBrevoAdmin(@RequestParam(required = false) String email) {
        String targetEmail = (email != null && !email.isEmpty()) ? email : "asmaaelmarjani301@gmail.com";
        
        emailService.sendTestEmail(targetEmail);
        
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Test Brevo</title>
                <style>
                    body { font-family: Arial, sans-serif; padding: 40px; text-align: center; background: #f5f5f5; }
                    .card { background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); max-width: 500px; margin: 0 auto; }
                    .success { border-left: 5px solid #4CAF50; }
                    .info { color: #666; font-size: 14px; margin-top: 20px; }
                    .btn { display: inline-block; padding: 10px 20px; background: #2196F3; color: white; text-decoration: none; border-radius: 5px; margin-top: 20px; }
                </style>
            </head>
            <body>
                <div class="card success">
                    <h2>✅ Test Brevo lancé !</h2>
                    <p>Un email test a été envoyé à : <strong>%s</strong></p>
                    <p>Vérifiez votre boîte de réception dans quelques instants.</p>
                    
                    <div class="info">
                        <p><strong>Note :</strong> Les premiers emails peuvent arriver dans les spams.</p>
                        <p>Ajoutez <strong>9edf9f001@smtp-brevo.com</strong> à vos contacts.</p>
                    </div>
                    
                    <div style="margin-top: 30px;">
                        <a href="/admin/dashboard" class="btn">Retour au tableau de bord</a>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(targetEmail);
    }
    
    // Version simple pour test rapide (sans sécurité)
    @GetMapping("/test-email")
    @ResponseBody
    public String testEmailSimple() {
        try {
            emailService.sendTestEmail("asmaaelmarjani301@gmail.com");
            return "✅ Test email envoyé à asmaaelmarjani301@gmail.com ! Vérifiez votre boîte de réception.";
        } catch (Exception e) {
            return "❌ Erreur : " + e.getMessage();
        }
    }
}