package com.doanforces.util;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class MailUtil {

    @Value("${spring.mail.username}")
    private String sender;

    @Autowired private JavaMailSender javaMailSender;

    @Async
    public void send(MailDetails mailDetails) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(mailDetails.getRecipient());
        message.setSubject(mailDetails.getSubject());
        message.setText(mailDetails.getContent());

        javaMailSender.send(message);
    }
}
