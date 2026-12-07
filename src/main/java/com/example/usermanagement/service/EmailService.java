package com.example.usermanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    @Value("${app.verification.base-url}")
    private String baseUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendVerificationEmail(String to, String token) {
        String link = baseUrl + "/auth/verify?token=" + token;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("no-reply@usermanagement.com");
        message.setTo(to);
        message.setSubject("Confirma tu cuenta");
        message.setText("Haz clic en el siguiente enlace para activar tu cuenta:\n" + link);
        mailSender.send(message);
    }
}
