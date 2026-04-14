package com.guideride.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

	@Autowired
	private JavaMailSender emailSender;

	@Value("${spring.mail.host:}")
	private String mailHost;

	@Value("${spring.mail.username:}")
	private String mailUsername;

	public void sendRegistrationEmail(String to, String subject, String text) {
		if (mailHost == null || mailHost.isBlank() || mailUsername == null || mailUsername.isBlank()) {
			return;
		}

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(mailUsername);
		message.setTo(to);
		message.setSubject(subject);
		message.setText(text);

		try {
			emailSender.send(message);
		} catch (Exception ex) {
			logger.warn("Failed to send registration email to {}", to, ex);
		}
	}
}
