package com.example.quanlysinhvien.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.model.YeuCauQuenMK;
import com.example.quanlysinhvien.repository.SinhVienRepository;
import com.example.quanlysinhvien.repository.YeuCauQuenMKRepository;

@Service
public class ScheduledTaskService {

    private final YeuCauQuenMKRepository otpRepository;
    private final SinhVienRepository sinhVienRepository;
    private final GiaoDichHocPhiService giaoDichHocPhiService;

    public ScheduledTaskService(YeuCauQuenMKRepository otpRepository,
                                SinhVienRepository sinhVienRepository,
                                GiaoDichHocPhiService giaoDichHocPhiService) {
        this.otpRepository = otpRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.giaoDichHocPhiService = giaoDichHocPhiService;
    }

    // Automatically clean up expired OTP requests every 30 minutes
    @Scheduled(cron = "0 */30 * * * *")
    @Transactional
    public void donDepOtpHetHan() {
        System.out.println("[SCHEDULED TASK] >>> Starting cleanup of expired OTP requests...");
        List<YeuCauQuenMK> list = otpRepository.findByTrangThaiOrderByThoiGianGuiDesc("Chờ xử lý");
        LocalDateTime now = LocalDateTime.now();
        int count = 0;
        for (YeuCauQuenMK yc : list) {
            if (yc.getExpiredAt() != null && yc.getExpiredAt().isBefore(now)) {
                yc.setTrangThai("Hết hạn");
                otpRepository.save(yc);
                count++;
            }
        }
        System.out.println("[SCHEDULED TASK] >>> Cleanup complete! Marked " + count + " expired OTP requests.");
    }

    // Automatically remind student about tuition debt at 8 AM daily (cron="0 0 8 * * *")
    // For easier testing/demo, we can configure execution time or print to console
    @Scheduled(cron = "0 0 8 * * *")
    public void guiEmailNhacNhoHocPhi() {
        System.out.println("[SCHEDULED TASK] >>> Scanning student list for tuition debt to send reminders...");
        List<SinhVien> sinhViens = sinhVienRepository.findAll();
        int count = 0;
        for (SinhVien sv : sinhViens) {
            double no = giaoDichHocPhiService.getHocPhiConNoCuaSinhVien(sv.getId());
            if (no > 0) {
                // Simulate sending tuition debt reminder email to Console
                System.out.println("\n[SYSTEM TUITION EMAIL REMINDER] >>> Sending email to student: " + sv.getHoTen() + " (" + sv.getEmail() + ")");
                System.out.println("[SYSTEM TUITION EMAIL REMINDER] >>> Content: Reminder of your tuition debt of " + String.format("%,.0f", no) + " VND. Please pay soon.\n");
                count++;
            }
        }
        System.out.println("[SCHEDULED TASK] >>> Tuition reminder emails sent successfully to " + count + " students.");
    }
}
