package com.example.quanlysinhvien.controller;

import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.service.ThoiKhoaBieuService;
import com.example.quanlysinhvien.repository.SinhVienRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class ThoiKhoaBieuController {

    private final ThoiKhoaBieuService thoiKhoaBieuService;
    private final SinhVienRepository sinhVienRepo; // Injected repository

    public ThoiKhoaBieuController(ThoiKhoaBieuService thoiKhoaBieuService,
            SinhVienRepository sinhVienRepo) { // Added constructor parameter
        this.thoiKhoaBieuService = thoiKhoaBieuService;
        this.sinhVienRepo = sinhVienRepo; // Injected repository
    }

    @GetMapping("/sinhvien/lichhoc")
    public String thoiKhoaBieu(
            @RequestParam(defaultValue = "1") Integer hocKy,
            @RequestParam(defaultValue = "2025-2026") String namHoc,
            Model model,
            Principal principal) {

        String email = principal.getName();
        SinhVien sv = sinhVienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Map<Integer, List<LopHocPhan>> lichHoc = thoiKhoaBieuService.getLichHocBySinhVien(sv.getId(), hocKy,
                namHoc);

        int dow = LocalDate.now().getDayOfWeek().getValue();
        int ngayHienTai = (dow == 7) ? 1 : dow + 1;

        model.addAttribute("lichHoc", lichHoc);
        model.addAttribute("ngayHienTai", ngayHienTai);
        model.addAttribute("hocKy", hocKy);
        model.addAttribute("namHoc", namHoc);
        model.addAttribute("sinhVien", sv);

        return "student/lich-hoc";
    }
}