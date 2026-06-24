package com.example.quanlysinhvien.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Override
    public void sendResetPasswordEmail(String toEmail, String tokenLink) {
        logger.info("-----------------------------------------------------------------");
        logger.info("SIMULATING PASSWORD RESET EMAIL SENDING:");
        logger.info("To: {}", toEmail);
        logger.info("Content: Please click the following link to reset your password (valid for 15 minutes):");
        logger.info("Link: {}", tokenLink);
        logger.info("-----------------------------------------------------------------");
        
        // Print to console to easily copy/paste when testing
        System.out.println("\n[SYSTEM EMAIL SIMULATION] >>> Sent password reset email to: " + toEmail);
        System.out.println("[SYSTEM EMAIL SIMULATION] >>> Recovery link: " + tokenLink + "\n");
    }
}
