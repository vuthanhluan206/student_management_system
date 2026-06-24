package com.example.quanlysinhvien.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;
import com.example.quanlysinhvien.service.GiangVienService;
import com.example.quanlysinhvien.service.LichGiangDayService;
import com.example.quanlysinhvien.service.NhanvienService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/nhanvien")
public class NhanvienController {
    // Required business services for lecturer
    private final NhanvienService nhanvienService;
    private final LichGiangDayService lichGiangDayService;
    private final GiangVienService giangVienService;

    // Inject services via Constructor
    public NhanvienController(NhanvienService nhanvienService, GiangVienService giangVienService,
            LichGiangDayService lichGiangDayService) {
        this.nhanvienService = nhanvienService;
        this.lichGiangDayService = lichGiangDayService;
        this.giangVienService = giangVienService;
    }

    // -------------------------------------------------------------------------
    // GET /nhanvien/trangchu
    // Display lecturer/staff dashboard home page
    // -------------------------------------------------------------------------
    @GetMapping("/trangchu")
    public String showTCN() {
        return ("lecturer/trang-chu");
    }

    // -------------------------------------------------------------------------
    // GET /nhanvien/trangcanhan
    // Display lecturer/staff profile and populate values into the update form
    // -------------------------------------------------------------------------
    @GetMapping("/trangcanhan")
    public String trangCanNhan(Model model, Principal principal) {
        // Get email information from the current session
        String email = principal.getName();
        Nhanvien nv = nhanvienService.getNhanvienByEmail(email);

        // Create DTO object to support phone number and address update
        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setSdt(nv.getSdt());
        dto.setDiaChi(nv.getDiaChi());

        // Calculate teaching statistics of the lecturer
        List<LopHocPhan> listLop = giangVienService.getDanhSachLopPhuTrach(nv.getId());
        int soLopDay = listLop != null ? listLop.size() : 0;
        int tongSVDoc = 0;
        if (listLop != null) {
            for (LopHocPhan lhp : listLop) {
                if (lhp.getDanhSachKetQua() != null) {
                    tongSVDoc += lhp.getDanhSachKetQua().size();
                }
            }
        }

        model.addAttribute("nhanvien", nv);
        model.addAttribute("updateProfileDTO", dto);
        model.addAttribute("soLopDay", soLopDay);
        model.addAttribute("tongSVDoc", tongSVDoc);

        return "lecturer/tcn";
    }

    // -------------------------------------------------------------------------
    // POST /nhanvien/trangcanhan/capnhat
    // Process contact details update (phone number, address) for the lecturer/staff
    // -------------------------------------------------------------------------
    @PostMapping("/trangcanhan/capnhat")
    public String capNhat(
            @Valid @ModelAttribute("updateProfileDTO") UpdateProfileDTO dto,
            BindingResult result,
            Model model,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        String email = principal.getName();
        Nhanvien nv = nhanvienService.getNhanvienByEmail(email);

        // If there are validation errors, return to profile page and automatically open edit Modal
        if (result.hasErrors()) {
            model.addAttribute("nhanvien", nv);
            model.addAttribute("updateProfileDTO", dto);
            model.addAttribute("showModal", true);
            return "lecturer/tcn";
        }

        // Perform information update via Service
        nhanvienService.capNhatThongTin(email, dto);
        redirectAttributes.addFlashAttribute("successMsg", "Cập nhật thông tin thành công!");
        return "redirect:/nhanvien/trangcanhan";
    }

    // -------------------------------------------------------------------------
    // GET /nhanvien/lichtrinh
    // Display teaching schedule of the lecturer by semester and academic year
    // -------------------------------------------------------------------------
    @GetMapping("/lichtrinh")
    public String lichGiangDay(
            @RequestParam(required = false, defaultValue = "1") Integer hocKy,
            @RequestParam(required = false, defaultValue = "2025-2026") String namHoc,
            Model model,
            Principal principal) {
        String email = principal.getName();

        // Get teaching schedule grouped by day of the week (Monday -> Sunday)
        Map<Integer, List<LopHocPhan>> lichTheoThu = lichGiangDayService.getLichTheoThu(email, hocKy, namHoc);

        model.addAttribute("lichTheoThu", lichTheoThu);
        model.addAttribute("hocKyChon", hocKy);
        model.addAttribute("namHocChon", namHoc);

        return "lecturer/lich-trinh";
    }

    // -------------------------------------------------------------------------
    // GET /nhanvien/loppt
    // Display assigned course classes list. If a specific class is selected, display registered students for grading.
    // -------------------------------------------------------------------------
    @GetMapping("/loppt")
    public String trangLopPhuTrach(
            @RequestParam(required = false) Principal principal,
            @RequestParam(required = false) Integer idLop,
            Model model) {
        // Fallback for Principal resolution in method arguments if mapping issues arise
        if (principal == null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                final String currentPrincipalName = auth.getName();
                principal = new Principal() {
                    @Override
                    public String getName() {
                        return currentPrincipalName;
                    }
                };
            }
        }
        if (principal == null) {
            return "redirect:/login";
        }
        String email = principal.getName();
        Nhanvien gv = giangVienService.findByEmail(email);
        if (gv == null)
            return "redirect:/login";

        // Get all course classes assigned to this lecturer
        List<LopHocPhan> danhSachLop = giangVienService.getDanhSachLopPhuTrach(gv.getId());
        model.addAttribute("danhSachLop", danhSachLop);

        // If lecturer selects a course class to view details
        if (idLop != null) {
            LopHocPhan lopDaChon = giangVienService.getLopById(idLop);
            // Security check: ensure the lecturer can only view classes they teach
            if (lopDaChon == null || lopDaChon.getGiangVien().getId() != gv.getId()) {
                return "redirect:/nhanvien/loppt";
            }
            // Get the grades/results list of students in the class
            List<KetQuaHocTap> danhSachKetQua = giangVienService.getDanhSachKetQua(idLop);
            model.addAttribute("lopDaChon", lopDaChon);
            model.addAttribute("danhSachKetQua", danhSachKetQua);
        }

        return "lecturer/lop-pt";
    }

    // -------------------------------------------------------------------------
    // POST /nhanvien/luudiem
    // Process saving and updating grade sheet (attendance, midterm, final) for the course class
    // -------------------------------------------------------------------------
    @PostMapping("/luudiem")
    public String luuDiem(
            @RequestParam("idLopHP") int idLopHP,
            @RequestParam(value = "idSV", required = false) List<Integer> danhSachIdSV,
            @RequestParam(value = "diemChuyenCan", required = false) List<Float> danhSachCC,
            @RequestParam(value = "diemGiuaKy", required = false) List<Float> danhSachGK,
            @RequestParam(value = "diemCuoiKy", required = false) List<Float> danhSachCK,
            Principal principal,
            RedirectAttributes ra) {

        if (principal == null) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                final String currentPrincipalName = auth.getName();
                principal = new Principal() {
                    @Override
                    public String getName() {
                        return currentPrincipalName;
                    }
                };
            }
        }
        if (principal == null) {
            return "redirect:/login";
        }
        String email = principal.getName();
        Nhanvien gv = giangVienService.findByEmail(email);
        if (gv == null)
            return "redirect:/login";

        // Check if student list submitted is empty
        if (danhSachIdSV == null || danhSachIdSV.isEmpty()) {
            ra.addFlashAttribute("error", "⚠️ Chưa có sinh viên nào được nhập điểm.");
            return "redirect:/nhanvien/loppt?idLop=" + idLopHP;
        }

        try {
            LopHocPhan lop = giangVienService.getLopById(idLopHP);
            // Check permissions to edit the grade sheet of the class
            if (lop.getGiangVien().getId() != gv.getId()) {
                ra.addFlashAttribute("error", "Bạn không có quyền chỉnh sửa lớp này.");
                return "redirect:/nhanvien/loppt";
            }
            // Call service to save, calculate final grade, and grade classification
            giangVienService.luuBangDiem(idLopHP, danhSachIdSV, danhSachCC, danhSachGK, danhSachCK);
            ra.addFlashAttribute("success", "Lưu bảng điểm thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        return "redirect:/nhanvien/loppt?idLop=" + idLopHP;
    }
}
