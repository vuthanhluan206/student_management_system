package com.example.quanlysinhvien.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.model.YeuCauQuenMK;
import com.example.quanlysinhvien.repository.SinhVienRepository;
import com.example.quanlysinhvien.repository.YeuCauQuenMKRepository;

import jakarta.transaction.Transactional;

@Service
public class YeuCauQuenMKService {

    private final YeuCauQuenMKRepository repository;

    private final SinhVienRepository sinhVienRepository;
    private final PasswordEncoder passwordEncoder;

    public YeuCauQuenMKService(YeuCauQuenMKRepository repository, SinhVienRepository sinhVienRepository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.sinhVienRepository = sinhVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Student sends forgot password request
    @Transactional
    public void guiYeuCau(String maSV, String email, String lyDo) {
        System.out.println(">>> Saving request: " + maSV + " | " + email);

        SinhVien sv = sinhVienRepository.findByMaSV(maSV)
                .orElseThrow(() -> new RuntimeException("Student ID not found!"));

        if (!sv.getEmail().trim().equalsIgnoreCase(email.trim())) {
            throw new RuntimeException("Email does not match the student ID!");
        }

        // Generate random 6-digit OTP code
        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));

        YeuCauQuenMK yc = new YeuCauQuenMK();
        yc.setMaSV(maSV);
        yc.setEmail(email);
        yc.setLyDo(lyDo);
        yc.setOtpCode(otp);
        yc.setExpiredAt(java.time.LocalDateTime.now().plusMinutes(10)); // Expires after 10 minutes
        yc.setSoLanThu(0);

        repository.save(yc);
        System.out.println("\n[OTP GENERATION] >>> Student " + maSV + " requested password reset. OTP: " + otp);
        System.out.println("[OTP GENERATION] >>> This OTP is valid until: " + yc.getExpiredAt() + "\n");
    }

    @Transactional
    public boolean verifyOtp(String maSV, String otp) {
        YeuCauQuenMK yc = repository.findFirstByMaSVAndTrangThaiOrderByThoiGianGuiDesc(maSV, "Chờ xử lý")
                .orElseThrow(() -> new RuntimeException("No pending forgot password request found!"));

        if (yc.getExpiredAt().isBefore(java.time.LocalDateTime.now())) {
            yc.setTrangThai("Hết hạn");
            repository.save(yc);
            throw new RuntimeException("OTP expired! Please request a new code.");
        }

        if (yc.getSoLanThu() >= 5) {
            throw new RuntimeException("You have exceeded the maximum number of OTP attempts (5 times)!");
        }

        if (!yc.getOtpCode().equals(otp)) {
            yc.setSoLanThu(yc.getSoLanThu() + 1);
            repository.save(yc);
            throw new RuntimeException("Incorrect OTP! Attempt " + yc.getSoLanThu() + "/5");
        }

        return true;
    }

    // Admin retrieves the list of pending requests
    public List<YeuCauQuenMK> getDanhSach() {
        // Only return requests with status "Pending"
        return repository.findByTrangThaiOrderByThoiGianGuiDesc("Chờ xử lý");
    }

    // Admin resets the password to a random value for the student
    @Transactional
    public String resetMatKhau(int yeuCauId) {
        // 1. Find the forgot password request in the DB
        YeuCauQuenMK yc = repository.findById(yeuCauId)
                .orElseThrow(() -> new RuntimeException("Forgot password request not found!"));

        // 2. Find the corresponding student info based on student ID
        SinhVien sv = sinhVienRepository.findByMaSV(yc.getMaSV())
                .orElseThrow(() -> new RuntimeException("Student not found in system!"));

        // 3. Generate a random new password of 8 characters for security
        String newPassword = java.util.UUID.randomUUID().toString().substring(0, 8);

        // 4. Encode the new password and update it for the student
        sv.setPassword(passwordEncoder.encode(newPassword));
        sinhVienRepository.save(sv);

        // 5. Save the plain password in the request so the Admin can view/copy and provide it to the student
        yc.setMatKhauMoi(newPassword);
        yc.setTrangThai("Đã xử lý");
        repository.save(yc);

        // Return the raw random password to display it in the UI controller
        return newPassword;
    }
}
