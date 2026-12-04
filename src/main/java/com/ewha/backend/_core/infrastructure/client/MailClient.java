package com.ewha.backend._core.infrastructure.client;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ewha.backend._core.config.properties.MailProperties;

/**
 * 메일을 보낸다. 따로 실행하므로 응답 시간으로 발송 여부를 알 수 없다.
 */
@Slf4j
@Component
@EnableConfigurationProperties(MailProperties.class)
public class MailClient {

    private final JavaMailSender mailSender;
    private final String         from;

    public MailClient(JavaMailSender mailSender, MailProperties properties) {
        this.mailSender = mailSender;
        this.from = properties.from();
    }

    @Async
    public void send(String to, String subject, String text) {
        if (!StringUtils.hasText(from)) {
            log.warn("[Mail] MAIL_FROM이 없어 메일을 보내지 않습니다.");
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
        } catch (MailException e) {
            // 예외 메시지에는 받는 사람 주소가 들어 있을 수 있다
            log.error("[Mail] 발송 실패: {}", e.getClass().getSimpleName());
        }
    }
}
