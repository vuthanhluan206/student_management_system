package com.example.quanlysinhvien.controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.HocPhan;
import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.model.GiaoDichHocPhi;
import com.example.quanlysinhvien.service.KetQuaHocTapService;
import com.example.quanlysinhvien.service.GiaoDichHocPhiService;
import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@Controller
@RequestMapping("/sinhvien")
public class SinhVienController {

    private final KetQuaHocTapService ketQuaService;
    private final SinhVienRepository sinhVienRepo;
    private final KetQuaHocTapRepository ketQuaRepo;
    private final GiaoDichHocPhiService giaoDichHocPhiService;

    public SinhVienController(KetQuaHocTapService ketQuaService,
            SinhVienRepository sinhVienRepo,
            KetQuaHocTapRepository ketQuaRepo,
            GiaoDichHocPhiService giaoDichHocPhiService) {
        this.ketQuaService = ketQuaService;
        this.sinhVienRepo = sinhVienRepo;
        this.ketQuaRepo = ketQuaRepo;
        this.giaoDichHocPhiService = giaoDichHocPhiService;
    }

    @GetMapping("/diem")
    public String xemKetQua(
            @RequestParam(required = false) Integer hocKy,
            @RequestParam(required = false) String namHoc,
            Model model,
            Principal principal) {
        String email = principal.getName();

        List<KetQuaHocTap> danhSach;
        if (hocKy != null && namHoc != null) {
            danhSach = ketQuaService.getKetQuaByHocKy(email, hocKy, namHoc);
        } else {
            danhSach = ketQuaService.getAllKetQua(email);
        }

        double gpa = ketQuaService.tinhGPA(danhSach);
        double tb10 = ketQuaService.tinhTBHe10(danhSach);
        int tinChiTichLuy = ketQuaService.tinhTinChiTichLuy(danhSach);

        model.addAttribute("danhSachKetQua", danhSach);
        model.addAttribute("gpa", String.format("%.2f", gpa));
        model.addAttribute("tb10", String.format("%.2f", tb10));
        model.addAttribute("tinChiTichLuy", tinChiTichLuy);
        model.addAttribute("xepLoai", ketQuaService.xepLoai(gpa));
        model.addAttribute("hocKyChon", hocKy);
        model.addAttribute("namHocChon", namHoc);

        return "student/diem";
    }

    @GetMapping("/taichinh")
    public String xemTaiChinh(
            @RequestParam(required = false) Integer hocKy,
            @RequestParam(required = false) String namHoc,
            Model model,
            Principal principal) {
        String email = principal.getName();
        SinhVien sv = sinhVienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        int hk = (hocKy != null) ? hocKy : 1;
        String nh = (namHoc != null) ? namHoc : "2025-2026";

        List<KetQuaHocTap> danhSach = ketQuaRepo
                .findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(sv.getId(), hk, nh);

        List<Map<String, Object>> chiTiet = new ArrayList<>();
        long hocPhiHocKy = 0;

        for (KetQuaHocTap kq : danhSach) {
            Map<String, Object> item = new HashMap<>();
            HocPhan hp = kq.getLopHocPhan().getHocPhan();

            int donGia = (hp.getHocPhi() != null) ? hp.getHocPhi() : 0;
            int soTC = (hp.getSoTinChi() != null) ? hp.getSoTinChi() : 0;
            long thanhTien = (long) donGia * soTC;
            hocPhiHocKy += thanhTien;

            item.put("kq", kq);
            item.put("donGia", donGia);
            item.put("soTinChi", soTC);
            item.put("thanhTien", thanhTien);
            chiTiet.add(item);
        }

        // Statistics for the whole program
        double tongHocPhiToanKhoa = giaoDichHocPhiService.getTongHocPhiCuaSinhVien(sv.getId());
        double hocPhiDaDong = giaoDichHocPhiService.getHocPhiDaDongCuaSinhVien(sv.getId());
        double hocPhiConNo = giaoDichHocPhiService.getHocPhiConNoCuaSinhVien(sv.getId());
        List<GiaoDichHocPhi> lichSuGiaoDich = giaoDichHocPhiService.getHistoryForStudent(sv.getId());

        model.addAttribute("chiTiet", chiTiet);
        model.addAttribute("hocPhiHocKy", hocPhiHocKy);
        model.addAttribute("tongHocPhi", tongHocPhiToanKhoa);
        model.addAttribute("hocPhiDaDong", hocPhiDaDong);
        model.addAttribute("hocPhiConNo", hocPhiConNo);
        model.addAttribute("lichSuGiaoDich", lichSuGiaoDich);
        model.addAttribute("hocKyChon", hk);
        model.addAttribute("namHocChon", nh);
        model.addAttribute("sinhVien", sv);

        return "student/tai-chinh";
    }

    @PostMapping("/taichinh/thanhtoan")
    public String taoYeuCauThanhToan(@RequestParam("soTien") double soTien,
                                     Principal principal,
                                     RedirectAttributes ra) {
        String email = principal.getName();
        SinhVien sv = sinhVienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        try {
            double conNo = giaoDichHocPhiService.getHocPhiConNoCuaSinhVien(sv.getId());
            if (soTien <= 0 || soTien > conNo) {
                ra.addFlashAttribute("errorMsg", "Số tiền thanh toán phải lớn hơn 0 và không vượt quá số nợ học phí hiện tại!");
                return "redirect:/sinhvien/taichinh";
            }

            GiaoDichHocPhi gd = giaoDichHocPhiService.taoYeuCauThanhToan(sv.getId(), soTien, "VIETQR", "Nộp học phí");
            ra.addFlashAttribute("showQR", gd.getMaGiaoDich());
            ra.addFlashAttribute("soTienThanhToan", soTien);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Lỗi tạo yêu cầu thanh toán: " + e.getMessage());
        }

        return "redirect:/sinhvien/taichinh";
    }

    @PostMapping("/taichinh/xacnhan")
    public String xacNhanThanhToan(@RequestParam("maGiaoDich") String maGiaoDich,
                                   Principal principal,
                                   RedirectAttributes ra) {
        String email = principal.getName();
        sinhVienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        try {
            giaoDichHocPhiService.xacNhanThanhToan(maGiaoDich, "THANH_CONG");
            ra.addFlashAttribute("successMsg", "Thanh toán học phí thành công! Số dư học phí đã được cập nhật.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", "Lỗi xác thực giao dịch: " + e.getMessage());
        }

        return "redirect:/sinhvien/taichinh";
    }
}