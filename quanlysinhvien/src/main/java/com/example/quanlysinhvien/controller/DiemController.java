package com.example.quanlysinhvien.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.service.DiemService;

@Controller
@RequestMapping("/admin/diem")
public class DiemController {

    @Autowired
    private DiemService diemService;

    // ---------------------------------------------------------------
    // GET /admin/diem
    // Select course class page for entering/editing grades
    // -> Thymeleaf: admin/nhap-diem.html
    // -> Model: listLopHP
    // ---------------------------------------------------------------
    @GetMapping
    public String danhSachLopHocPhan(Model model) {
        List<LopHocPhan> listLopHP = diemService.getAllLopHocPhan();
        model.addAttribute("listLopHP", listLopHP);
        model.addAttribute("currentPage", "diem");
        return "admin/nhap-diem";
    }

    // ---------------------------------------------------------------
    // GET /admin/diem/lophocphan/{id}
    // Detailed grade table of a course class
    // -> Thymeleaf: layout/diem/update.html
    // -> Model: lophocphan, listDiem
    // ---------------------------------------------------------------
    @GetMapping("/lophocphan/{id}")
    public String bangDiemChiTiet(@PathVariable Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {
        Optional<LopHocPhan> opt = diemService.getLopHocPhanById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy lớp học phần!");
            return "redirect:/admin/diem";
        }

        List<KetQuaHocTap> listDiem = diemService.getDiemByLopHocPhan(id);
        model.addAttribute("lophocphan", opt.get());
        model.addAttribute("listDiem", listDiem);
        return "layout/diem/update";
    }

    // ---------------------------------------------------------------
    // POST /admin/diem/update-inline
    // Save grades inline from the Edit/Save button on each student row
    //
    // Params received from HTML form:
    // id -> ID of KetQua record to update
    // lopHocPhanId -> to redirect to the correct class after saving
    // diemChuyenCan -> Float, nullable
    // diemGiuaKy -> Float, nullable
    // diemCuoiKy -> Float, nullable
    // ---------------------------------------------------------------
    @PostMapping("/update-inline")
    public String updateDiemInline(@RequestParam Integer id,
            @RequestParam Integer lopHocPhanId,
            @RequestParam(required = false) Float diemChuyenCan,
            @RequestParam(required = false) Float diemGiuaKy,
            @RequestParam(required = false) Float diemCuoiKy,
            RedirectAttributes redirectAttributes) {
        try {
            validateDiem(diemChuyenCan, "Chuyên Cần");
            validateDiem(diemGiuaKy, "Giữa Kỳ");
            validateDiem(diemCuoiKy, "Cuối Kỳ");

            diemService.capNhatDiem(id, diemChuyenCan, diemGiuaKy, diemCuoiKy);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật điểm thành công!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi cập nhật điểm: " + e.getMessage());
        }

        return "redirect:/admin/diem/lophocphan/" + lopHocPhanId;
    }

    // ---------------------------------------------------------------
    // GET /admin/diem/delete/{id}?lopHocPhanId=xxx
    // Delete a grade record, redirect back to the class page after deletion
    //
    // In HTML passed with additional lopHocPhanId in URL:
    // th:href="@{/admin/diem/delete/{id}(id=${d.id},
    // lopHocPhanId=${lophocphan.id})}"
    // ---------------------------------------------------------------
    @GetMapping("/delete/{id}")
    public String xoaDiem(@PathVariable Integer id,
            @RequestParam(required = false) Integer lopHocPhanId,
            RedirectAttributes redirectAttributes) {
        try {
            // If lopHocPhanId is not passed, get it from the record before deleting
            if (lopHocPhanId == null) {
                Optional<KetQuaHocTap> kq = diemService.getKetQuaById(id);
                lopHocPhanId = kq.map(k -> k.getLopHocPhan().getId()).orElse(null);
            }

            diemService.xoaKetQua(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa bản ghi điểm thành công!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xóa: " + e.getMessage());
        }

        if (lopHocPhanId != null) {
            return "redirect:/admin/diem/lophocphan/" + lopHocPhanId;
        }
        return "redirect:/admin/diem";
    }

    // ---------------------------------------------------------------
    // HELPER: Validate grade must be between 0 and 10
    // ---------------------------------------------------------------
    private void validateDiem(Float diem, String tenDiem) {
        if (diem != null && (diem < 0f || diem > 10f)) {
            throw new IllegalArgumentException("Điểm " + tenDiem + " phải trong khoảng 0 - 10!");
        }
    }
}
