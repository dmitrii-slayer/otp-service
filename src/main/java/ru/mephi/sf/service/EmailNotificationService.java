package ru.mephi.sf.service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import ru.mephi.sf.exception.EmailSendingException;

import java.io.IOException;
import java.util.Properties;

@Slf4j
@Service
public class EmailNotificationService {

    private final Session session;
    @Value("${email.username}")
    private String username;

    @Value("${email.password}")
    private String password;

    @Value("${email.from}")
    private String fromEmail;

    public EmailNotificationService() {
        Properties config = loadConfig();
        this.username = config.getProperty("email.username");
        this.password = config.getProperty("email.password");
        this.fromEmail = config.getProperty("email.from");
        this.session = Session.getInstance(config, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private Properties loadConfig() {
        try {
            Properties properties = new Properties();
            properties.load(new ClassPathResource("email.properties").getInputStream());
            return properties;
        } catch (IOException e) {
            throw new EmailSendingException("Failed to load email configuration", e);
        }
    }

    public void sendCode(String toEmail, String code) {
        log.info("Sending code to {}", toEmail);
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            message.setSubject("Your OTP Code");
            message.setText("Your verification code is: " + code);

            Transport.send(message);

            log.info("Code sent successfully to {}", toEmail);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}", toEmail, e);
            throw new EmailSendingException("Failed to send email", e);
        }
    }
}
