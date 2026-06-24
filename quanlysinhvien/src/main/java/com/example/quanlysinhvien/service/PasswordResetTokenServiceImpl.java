package com.example.quanlysinhvien.service;

import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.quanlysinhvien.model.PasswordResetToken;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.PasswordResetTokenRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@Service
public class PasswordResetTokenServiceImpl implements PasswordResetTokenService {

    private final PasswordResetTokenRepository tokenRepository;
    private final SinhVienRepository sinhVienRepository;

    public PasswordResetTokenServiceImpl(PasswordResetTokenRepository tokenRepository, SinhVienRepository sinhVienRepository) {
        this.tokenRepository = tokenRepository;
        this.sinhVienRepository = sinhVienRepository;
    }

    @Override
    @Transactional
    public String createTokenForStudent(String maSV, String email) {
        SinhVien sv = sinhVienRepository.findByMaSV(maSV)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + maSV));

        if (!sv.getEmail().equalsIgnoreCase(email)) {
            throw new RuntimeException("Provided email does not match the student email in the system!");
        }

        // Delete old tokens of this student first
        tokenRepository.deleteBySinhVienId(sv.getId());

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(
                token,
                sv,
                LocalDateTime.now().plusMinutes(15) // Expires after 15 minutes
        );

        tokenRepository.save(resetToken);
        return token;
    }

    @Override
    public boolean validateToken(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> !t.isExpired())
                .orElse(false);
    }

    @Override
    public SinhVien getStudentByToken(String token) {
        return tokenRepository.findByToken(token)
                .map(PasswordResetToken::getSinhVien)
                .orElseThrow(() -> new RuntimeException("Token is invalid or expired!"));
    }

    @Override
    @Transactional
    public void deleteToken(String token) {
        tokenRepository.findByToken(token).ifPresent(tokenRepository::delete);
    }
}
