package com.example.quanlysinhvien.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.model.YeuCauQuenMK;
import com.example.quanlysinhvien.service.YeuCauQuenMKService;
import com.example.quanlysinhvien.repository.SinhVienRepository;
import com.example.quanlysinhvien.repository.YeuCauQuenMKRepository;

@Controller
public class ForgotPasswordController {

    private final YeuCauQuenMKService yeuCauQuenMKService;
    private final YeuCauQuenMKRepository yeuCauQuenMKRepository;
    private final SinhVienRepository sinhVienRepository;
    private final PasswordEncoder passwordEncoder;

    public ForgotPasswordController(YeuCauQuenMKService yeuCauQuenMKService,
                                    YeuCauQuenMKRepository yeuCauQuenMKRepository,
                                    SinhVienRepository sinhVienRepository,
                                    PasswordEncoder passwordEncoder) {
        this.yeuCauQuenMKService = yeuCauQuenMKService;
        this.yeuCauQuenMKRepository = yeuCauQuenMKRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(@RequestParam("maSV") String maSV,
                                       @RequestParam("email") String email,
                                       RedirectAttributes redirectAttributes) {
        try {
            yeuCauQuenMKService.guiYeuCau(maSV, email, "Automatic password recovery request via OTP");
            redirectAttributes.addFlashAttribute("successMessage", "An OTP recovery code has been sent to your email (or recorded in console)! Please enter the OTP to reset your password.");
            return "redirect:/reset-password?maSV=" + maSV;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("quenMKError", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam(value = "maSV", required = false) String maSV, Model model) {
        model.addAttribute("maSV", maSV);
        return "layout/reset-password";
    }

    @PostMapping("/reset-password")
    public String handleResetPassword(@RequestParam("maSV") String maSV,
                                      @RequestParam("otp") String otp,
                                      @RequestParam("password") String newPassword,
                                      @RequestParam("confirmPassword") String confirmPassword,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Confirm password does not match!");
            model.addAttribute("maSV", maSV);
            return "layout/reset-password";
        }

        try {
            // 1. Verify OTP (check expiry, attempts limit, and match)
            yeuCauQuenMKService.verifyOtp(maSV, otp);

            // 2. Update password for student
            SinhVien sv = sinhVienRepository.findByMaSV(maSV)
                    .orElseThrow(() -> new RuntimeException("Student not found!"));
            sv.setPassword(passwordEncoder.encode(newPassword));
            sinhVienRepository.save(sv);

            // 3. Mark request as processed
            YeuCauQuenMK yc = yeuCauQuenMKRepository.findFirstByMaSVAndTrangThaiOrderByThoiGianGuiDesc(maSV, "Chờ xử lý")
                    .orElseThrow(() -> new RuntimeException("Corresponding request not found!"));
            yc.setTrangThai("Đã xử lý");
            yc.setMatKhauMoi("Updated via OTP");
            yeuCauQuenMKRepository.save(yc);

            redirectAttributes.addFlashAttribute("successMessage", "Password reset successful! Please log in with your new password.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("maSV", maSV);
            return "layout/reset-password";
        }
    }
}
