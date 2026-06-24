package com.example.quanlysinhvien.controller;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;
import com.example.quanlysinhvien.service.DangKyHocPhanService;
import com.example.quanlysinhvien.service.SinhVienIFService;
import com.example.quanlysinhvien.service.YeuCauQuenMKService;

import org.springframework.ui.Model;
import jakarta.validation.Valid;

@Controller
public class StudentController {
    @Autowired
    private YeuCauQuenMKService yeuCauQuenMKService;
    private final SinhVienIFService sinhVienService;

    private final DangKyHocPhanService dangKyService;

    // Update constructor (add new parameters)
    public StudentController(SinhVienIFService sinhVienService,
            DangKyHocPhanService dangKyService) {
        this.sinhVienService = sinhVienService;
        this.dangKyService = dangKyService;
    }

    @GetMapping("/sinhvien/trangchu")
    public String showtrangchusinhvien() {
        return ("student/trang-chu");
    }

    @GetMapping("/sinhvien/trangcanhan")
    public String showTCNsinhvien(Model model) {
        com.example.quanlysinhvien.model.SinhVien sv = sinhVienService.getCurrentSinhVien();
        
        int totalCredits = 0;
        float totalScoreSum = 0;
        int gradedCoursesCount = 0;
        if (sv.getDanhSachKetQuaHocTap() != null) {
            for (com.example.quanlysinhvien.model.KetQuaHocTap kq : sv.getDanhSachKetQuaHocTap()) {
                if (kq.getTrangThaiQuaMon() != null && kq.getTrangThaiQuaMon()) {
                    com.example.quanlysinhvien.model.HocPhan hp = kq.getLopHocPhan().getHocPhan();
                    if (hp != null) {
                        totalCredits += hp.getSoTinChi();
                    }
                }
                if (kq.getDiemTongKet() != null) {
                    totalScoreSum += kq.getDiemTongKet();
                    gradedCoursesCount++;
                }
            }
        }
        float gpa = gradedCoursesCount > 0 ? (totalScoreSum / gradedCoursesCount) : 0.0f;
        gpa = Math.round(gpa * 100.0f) / 100.0f;

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setSdt(sv.getSdt());
        dto.setDiaChi(sv.getDiaChi());
        
        model.addAttribute("sinhVien", sv);
        model.addAttribute("updateProfileDTO", dto);
        model.addAttribute("tongTinChiTichLuy", totalCredits);
        model.addAttribute("diemTrungBinh", gpa);
        return "student/tcn";
    }

    @PostMapping("/sinhvien/trangcanhan/capnhat")
    public String updateProfile(
            @Valid @ModelAttribute("updateProfileDTO") UpdateProfileDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("sinhVien", sinhVienService.getCurrentSinhVien());
            model.addAttribute("showModal", true);
            return "student/tcn";
        }
        sinhVienService.updateProfile(dto);
        redirectAttributes.addFlashAttribute("successMsg", "Cập nhật thành công!");
        return "redirect:/sinhvien/trangcanhan";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "layout/login";
    }

    // Add here
    @PostMapping("/quenmk")
    public String guiYeuCau(@RequestParam String maSV,
            @RequestParam String email,
            @RequestParam String lyDo,
            RedirectAttributes redirectAttributes) {
        try {
            yeuCauQuenMKService.guiYeuCau(maSV, email, lyDo);
            redirectAttributes.addFlashAttribute("quenMKSuccess", true);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("quenMKError", e.getMessage());
        }
        return "redirect:/login";
    }

    @GetMapping("/sinhvien/hocphan")
    public String showDangKyHocPhan(
            @RequestParam(defaultValue = "1") Integer hocKy,
            @RequestParam(defaultValue = "2024-2025") String namHoc,
            Model model) {

        List<LopHocPhan> danhSachLop = dangKyService.getDanhSachLop(hocKy, namHoc);

        // Avoid null when there is no data
        if (danhSachLop == null) {
            danhSachLop = new java.util.ArrayList<>();
        }

        Set<Integer> idLopDaDangKy = dangKyService.getIdLopDaDangKy(hocKy, namHoc);
        int tongTinChi = dangKyService.getTongTinChi(hocKy, namHoc);

        model.addAttribute("danhSachLop", danhSachLop);
        model.addAttribute("idLopDaDangKy", idLopDaDangKy);
        model.addAttribute("tongTinChi", tongTinChi);
        model.addAttribute("hocKy", hocKy);
        model.addAttribute("namHoc", namHoc);

        return "student/dk-hoc-phan";
    }

    @PostMapping("/sinhvien/hocphan/dang-ky")
    public String dangKy(
            @RequestParam int lopId,
            @RequestParam(defaultValue = "1") Integer hocKy,
            @RequestParam(defaultValue = "2024-2025") String namHoc,
            RedirectAttributes redirectAttributes) {
        try {
            dangKyService.dangKy(lopId);
            redirectAttributes.addFlashAttribute("successMsg", "Đăng ký học phần thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/sinhvien/hocphan?hocKy=" + hocKy + "&namHoc=" + namHoc;
    }

    @PostMapping("/sinhvien/hocphan/huy-dang-ky")
    public String huyDangKy(
            @RequestParam int lopId,
            @RequestParam(defaultValue = "1") Integer hocKy,
            @RequestParam(defaultValue = "2024-2025") String namHoc,
            RedirectAttributes redirectAttributes) {
        try {
            dangKyService.huyDangKy(lopId);
            redirectAttributes.addFlashAttribute("successMsg", "Hủy đăng ký thành công!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/sinhvien/hocphan?hocKy=" + hocKy + "&namHoc=" + namHoc;
    }

}
