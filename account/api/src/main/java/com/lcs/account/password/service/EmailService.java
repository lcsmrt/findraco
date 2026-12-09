package com.lcs.account.password.service;

import com.lcs.account.password.config.MailExecutorConfig;
import com.lcs.account.password.config.MailProperties;
import com.lcs.account.password.model.MailLanguage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final boolean local;

    public EmailService(
            ObjectProvider<JavaMailSender> mailSender, MailProperties mailProperties, Environment environment) {
        this.mailSender = mailSender.getIfAvailable();
        this.from = mailProperties.from();
        this.local = environment.matchesProfiles("local");
    }

    /**
     * Sends the reset link in the given language, on the mail executor: the caller has already answered by the time
     * it goes out. Delivery failures are logged, never thrown: the caller's response must not differ between known
     * and unknown e-mails.
     */
    @Async(MailExecutorConfig.MAIL_EXECUTOR)
    public void sendPasswordResetEmail(String to, String resetUrl, MailLanguage language) {
        long minutes = PasswordResetService.TOKEN_TTL.toMinutes();
        String text =
                switch (language) {
                    case EN -> """
                    You asked to reset the password of your account.

                    Open the link below to choose a new password (it expires in %d minutes):
                    %s

                    If this wasn't you, ignore this email.
                    """.formatted(minutes, resetUrl);
                    case PT_BR -> """
                    Você pediu para redefinir a senha da sua conta.

                    Abra o link abaixo para escolher uma nova senha (ele expira em %d minutos):
                    %s

                    Se não foi você, ignore este e-mail.
                    """.formatted(minutes, resetUrl);
                };
        String subject =
                switch (language) {
                    case EN -> "Reset your password";
                    case PT_BR -> "Redefina a sua senha";
                };
        if (mailSender == null) {
            // A live reset link in a shared log is an account takeover; only a developer's own run prints it.
            if (local) {
                logger.info("SMTP is not configured; password reset link: {}", resetUrl);
            } else {
                logger.warn("SMTP is not configured; a password reset e-mail was not sent.");
            }
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            // The exception can name the recipient, so only its type is logged.
            logger.error(
                    "Failed to send a password reset e-mail: {}",
                    exception.getClass().getSimpleName());
        }
    }
}
