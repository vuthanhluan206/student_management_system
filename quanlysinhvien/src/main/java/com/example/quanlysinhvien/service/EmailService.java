package com.example.quanlysinhvien.service;

public interface EmailService {
    void sendResetPasswordEmail(String toEmail, String tokenLink);
}
