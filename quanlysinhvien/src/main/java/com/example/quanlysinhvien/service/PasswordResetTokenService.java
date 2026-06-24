package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.SinhVien;

public interface PasswordResetTokenService {
    String createTokenForStudent(String maSV, String email);
    
    boolean validateToken(String token);
    
    SinhVien getStudentByToken(String token);
    
    void deleteToken(String token);
}
