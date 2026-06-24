package com.example.quanlysinhvien.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.quanlysinhvien.model.DiemDanh;
import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.service.DiemDanhService;
import com.example.quanlysinhvien.service.GiangVienService;
import com.example.quanlysinhvien.service.SinhVienIFService;

@Controller
public class DiemDanhController {

    private final DiemDanhService diemDanhService;
    private final GiangVienService giangVienService;
    private final SinhVienIFService sinhVienService;

    public DiemDanhController(DiemDanhService diemDanhService,
                              GiangVienService giangVienService,
                              SinhVienIFService sinhVienService) {
        this.diemDanhService = diemDanhService;
        this.giangVienService = giangVienService;
        this.sinhVienService = sinhVienService;
    }

    // -------------------------------------------------------------------------
    // LECTURER ATTENDANCE FOR COURSE CLASS
    // -------------------------------------------------------------------------
    @GetMapping("/nhanvien/diemdanh")
    public String showFormDiemDanh(@RequestParam("idLop") int idLop,
                                   @RequestParam(value = "ngay", required = false) String ngayStr,
                                   Principal principal,
                                   Model model) {
        String email = principal.getName();
        Nhanvien gv = giangVienService.findByEmail(email);
        if (gv == null) return "redirect:/login";

        LopHocPhan lop = giangVienService.getLopById(idLop);
        if (lop == null || lop.getGiangVien().getId() != gv.getId()) {
            return "redirect:/nhanvien/loppt";
        }

        LocalDate ngay = (ngayStr == null || ngayStr.isEmpty()) ? LocalDate.now() : LocalDate.parse(ngayStr);
        List<KetQuaHocTap> ketQuas = giangVienService.getDanhSachKetQua(idLop);
        List<DiemDanh> daDiemDanh = diemDanhService.getAttendanceForClassAndDate(idLop, ngay);

        // Create map storing attendance status and notes
        Map<Integer, String> mapTrangThai = new HashMap<>();
        Map<Integer, String> mapGhiChu = new HashMap<>();
        for (DiemDanh dd : daDiemDanh) {
            mapTrangThai.put(dd.getSinhVien().getId(), dd.getTrangThai());
            mapGhiChu.put(dd.getSinhVien().getId(), dd.getGhiChu());
        }

        model.addAttribute("lop", lop);
        model.addAttribute("ketQuas", ketQuas);
        model.addAttribute("ngay", ngay);
        model.addAttribute("mapTrangThai", mapTrangThai);
        model.addAttribute("mapGhiChu", mapGhiChu);

        return "lecturer/diem-danh";
    }

    @PostMapping("/nhanvien/diemdanh/save")
    public String saveDiemDanh(@RequestParam("idLop") int idLop,
                               @RequestParam("ngay") String ngayStr,
                               @RequestParam(value = "idSV", required = false) List<Integer> svIds,
                               @RequestParam(value = "trangThai", required = false) List<String> trangThais,
                               @RequestParam(value = "ghiChu", required = false) List<String> ghiChus,
                               Principal principal,
                               RedirectAttributes ra) {
        String email = principal.getName();
        Nhanvien gv = giangVienService.findByEmail(email);
        if (gv == null) return "redirect:/login";

        LopHocPhan lop = giangVienService.getLopById(idLop);
        if (lop == null || lop.getGiangVien().getId() != gv.getId()) {
            return "redirect:/nhanvien/loppt";
        }

        if (svIds == null || svIds.isEmpty()) {
            ra.addFlashAttribute("error", "Không có sinh viên nào để điểm danh.");
            return "redirect:/nhanvien/diemdanh?idLop=" + idLop + "&ngay=" + ngayStr;
        }

        LocalDate ngay = LocalDate.parse(ngayStr);
        try {
            for (int i = 0; i < svIds.size(); i++) {
                int svId = svIds.get(i);
                String trangThai = (trangThais != null && i < trangThais.size()) ? trangThais.get(i) : "CO_MAT";
                String ghiChu = (ghiChus != null && i < ghiChus.size()) ? ghiChus.get(i) : "";
                
                diemDanhService.saveAttendance(svId, idLop, ngay, trangThai, ghiChu);
            }
            ra.addFlashAttribute("success", "Điểm danh ngày " + ngay.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi điểm danh: " + e.getMessage());
        }

        return "redirect:/nhanvien/diemdanh?idLop=" + idLop + "&ngay=" + ngayStr;
    }

    // -------------------------------------------------------------------------
    // STUDENT VIEWS ATTENDANCE & DILIGENCE
    // -------------------------------------------------------------------------
    @GetMapping("/sinhvien/diemdanh")
    @SuppressWarnings("unchecked")
    public String viewAttendanceStudent(Model model) {
        SinhVien sv = sinhVienService.getCurrentSinhVien();
        List<DiemDanh> listAttendance = diemDanhService.getAttendanceForStudent(sv.getId());

        // Group statistics by course class
        Map<Integer, Map<String, Object>> mapStats = new HashMap<>();
        if (sv.getDanhSachKetQuaHocTap() != null) {
            for (KetQuaHocTap kq : sv.getDanhSachKetQuaHocTap()) {
                LopHocPhan lhp = kq.getLopHocPhan();
                if (lhp != null) {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("tenLop", lhp.getTenLopHP());
                    stats.put("maLop", lhp.getMaLopHP());
                    stats.put("coMat", 0);
                    stats.put("vangMat", 0);
                    stats.put("diMuon", 0);
                    stats.put("details", new ArrayList<DiemDanh>());
                    mapStats.put(lhp.getId(), stats);
                }
            }
        }

        // Populate actual attendance data
        for (DiemDanh dd : listAttendance) {
            int lopId = dd.getLopHocPhan().getId();
            if (mapStats.containsKey(lopId)) {
                Map<String, Object> stats = mapStats.get(lopId);
                List<DiemDanh> details = (List<DiemDanh>) stats.get("details");
                details.add(dd);

                String st = dd.getTrangThai();
                if ("CO_MAT".equalsIgnoreCase(st)) {
                    stats.put("coMat", (int) stats.get("coMat") + 1);
                } else if ("VANG_MAT".equalsIgnoreCase(st)) {
                    stats.put("vangMat", (int) stats.get("vangMat") + 1);
                } else if ("DI_MUON".equalsIgnoreCase(st)) {
                    stats.put("diMuon", (int) stats.get("diMuon") + 1);
                }
            }
        }

        model.addAttribute("mapStats", mapStats);
        model.addAttribute("sinhVien", sv);
        return "student/diem-danh";
    }
}
