package com.example.quanlysinhvien.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.quanlysinhvien.model.Khoa;
import com.example.quanlysinhvien.model.LopHanhChinh;
import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.service.KhoaService;
import com.example.quanlysinhvien.service.LopHanhChinhService;
import com.example.quanlysinhvien.service.NhanvienService;
import com.example.quanlysinhvien.service.SinhVienService;
import com.example.quanlysinhvien.service.YeuCauQuenMKService;
import com.example.quanlysinhvien.service.HocPhanService;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;
import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;
import com.example.quanlysinhvien.repository.ThongBaoRepository;
import jakarta.validation.Valid;

@Controller
public class AdminController {
    // Các dịch vụ được tiêm (inject) qua Constructor để quản lý sinh viên, lớp,
    // khoa và nhân viên
    private final SinhVienService sinhVienService;
    //
    //
    private final LopHanhChinhService lopHanhChinhService;
    private final NhanvienService nhanvienService;
    private final KhoaService khoaService;
    private final YeuCauQuenMKService yeuCauQuenMKService;
    private final HocPhanService hocPhanService;
    private final LopHocPhanRepository lopHocPhanRepository;
    private final KetQuaHocTapRepository ketQuaHocTapRepository;
    private final ThongBaoRepository thongBaoRepository;

    public AdminController(SinhVienService sinhVienService, LopHanhChinhService lopHanhChinhService,
            YeuCauQuenMKService yeuCauQuenMKService,
            KhoaService khoaService,
            NhanvienService nhanvienService,
            HocPhanService hocPhanService,
            LopHocPhanRepository lopHocPhanRepository,
            KetQuaHocTapRepository ketQuaHocTapRepository,
            ThongBaoRepository thongBaoRepository) {
        this.sinhVienService = sinhVienService;
        this.lopHanhChinhService = lopHanhChinhService;
        this.nhanvienService = nhanvienService;
        this.khoaService = khoaService;
        this.yeuCauQuenMKService = yeuCauQuenMKService;
        this.hocPhanService = hocPhanService;
        this.lopHocPhanRepository = lopHocPhanRepository;
        this.ketQuaHocTapRepository = ketQuaHocTapRepository;
        this.thongBaoRepository = thongBaoRepository;
    }

    // -------------------------------------------------------------------------
    // GET /admin/trangchu
    // Hiển thị trang tổng quan quản trị (Dashboard) bao gồm các thống kê
    // sinh viên, lớp hành chính, các khoa và danh sách yêu cầu cấp lại mật k
    // ẩu
    // -------------------------------------------------------------------------
    //
    @GetMapping("admin/trangchu")
    public String showTongQuan(Model model) {
        // Lấy tổng số lượng sinh viên hiện tại trong hệ thống
        long total = this.sinhVienService.countTotalSinhVien();
        model.addAttribute("tongSinhVien", total);

        // Chuẩn bị dữ liệu tăng trưởng sinh viên mặc định cho năm 2026 (12 tháng)
        List<Long> dataGrowth = new ArrayList<>();
        //
        for (int i = 1; i <= 12; i++) {
            if (i <= 6) {
                dataGrowth.add((long) (total * (0.85 + 0.15 * (i - 1) / 5.0)));
            } else {
                dataGrowth.add(total);
            }
        }
        model.addAttribute("dataGrowth", dataGrowth);

        // Lấy tổng số khoa trực thuộc trường
        long tongkhoa = this.khoaService.counttotalkhoa();
        model.addAttribute("tongkhoa", tongkhoa);

        // Lấy tổng số lớp hành chính hiện tại
        long tonglop = this.lopHanhChinhService.counttotallop();
        model.addAttribute("tonglop", tonglop);

        // Thống kê phân bổ sinh viên và tỷ lệ tốt nghiệp
        model.addAttribute("listKhoa", sinhVienService.getPhanTramTheoKhoa());
        model.addAttribute("tyLe", sinhVienService.getTyLeTotNghiep());

        // Lấy danh sách các yêu cầu quên mật khẩu đang chờ xử lý
        model.addAttribute("listYeuCau", yeuCauQuenMKService.getDanhSach());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        //
        String email = auth.getName();
        model.addAttribute("tenNguoiDung", nhanvienService.getTenNVByEmail(email));

        // Thêm thống kê mới cho Phase 2 & 3
        model.addAttribute("tongGiangVien", this.nhanvienService.countNhanvien());
        model.addAttribute("tongHocPhan", this.hocPhanService.countHocPhan());
        model.addAttribute("tongLopHP", this.lopHocPhanRepository.count());
        model.addAttribute("listGPA", this.ketQuaHocTapRepository.getAverageGPAByFaculty());
        model.addAttribute("listThongBao", this.thongBaoRepository.findTop5ByOrderByNgayTaoDesc());

        return "admin/trang-chu";
    }

    // -------------------------------------------------------------------------
    // GET /api/admin/student-growth
    // REST API trả về dữ liệu tăng trưởng sinh viên theo 12 tháng của năm được chọn
    // -------------------------------------------------------------------------
    @GetMapping("/api/admin/student-growth")
    @ResponseBody
    public List<Long> getStudentGrowth(@RequestParam(value = "year", defaultValue = "2026") int year) {
        long total = this.sinhVienService.countTotalSinhVien();
            // 
        List<Long> data = new ArrayList<>();

        if (year == 2026) {

            // sau
            for (int i = 1; i <= 12; i++) {
            // 
                if (i <= 6) {
                    data.add((long) (total * (0.85 + 0.15 * (i - 1) / 5.0)));
                } else {
                    data.add(total);
                }
            }
        } else if (year == 2025) {
            // Năm ngoái: tăng dần từ 70% đến 85% tổng số sinh viên hiện tại
            for (int i = 1; i <= 12; i++) {
            // 
                data.add((long) (total * (0.70 + 0.15 * (i - 1) / 11.0)));
            }
        } else if (year == 2024) {
            // Năm 2024: tăng dần từ 55% đến 70%
            for (int i = 1; i <= 12; i++) {
                data.add((long) (total * (0.55 + 0.15 * (i - 1) / 11.0)));
            }
        } else {
            // Năm 2023 hoặc cũ hơn: tăng dần từ 40% đến 55%
            for (int i = 1; i <= 12; i++) {
                data.add((long) (total * (0.40 + 0.15 * (i - 1) / 11.0)));
            }
        }
        return data;
    }

    // -------------------------------------------------------------------------
    // POST /admin/trangchu/reset/{id}
    // Thực hiện cấp lại mật khẩu ngẫu nhiên cho sinh viên và hiển thị mật khẩu mới
    // -----------------------------------------------------------------------
    //
    // -
    @PostMapping("/admin/trangchu/reset/{id}")
    public String resetMatKhau(@PathVariable("id") int id,
            RedirectAttributes redirectAttributes) {
        try {
            // Thực hiện sinh và mã hóa mật khẩu ngẫu nhiên mới, trả về mật khẩu thô
            String matKhauMoi = yeuCauQuenMKService.resetMatKhau(id);
            //
            // Flash mật khẩu mới lên giao diện cho Admin sao chép cấp cho sinh viên
            redirectAttributes.addFlashAttribute("successMessage",
                    //
                    "Reset mật khẩu thành công! Mật khẩu mới của sinh viên là: " + matKhauMoi);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/trangchu";
    }

    // -------------------------------------------------------------------------
    // GET /admin/sinhvien
    // Hiển thị danh sách sinh viên và hỗ trợ bộ lọc tìm kiếm theo từ khóa
    // -------------------------------------------------------------------------
    //
    @GetMapping("admin/sinhvien")
    public String showSinhVien(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        // Tìm kiếm danh sách sinh viên theo từ khóa (Mã SV hoặc Họ Tên)
        List<SinhVien> listSinhVien = this.sinhVienService.fetchSinhVien(keyword);
        model.addAttribute("listSinhVien", listSinhVien);
        model.addAttribute("keyword", keyword);

        // Đếm tổng số lượng sinh viên và phân loại theo trạng thái học tập
        long total = this.sinhVienService.countTotalSinhVien();
        //
        model.addAttribute("tongSinhVien", total);
        long totaldanghoc = this.sinhVienService.countSinhvienByTrangthai("Đang học");
        long totalbaoluu = this.sinhVienService.countSinhvienByTrangthai("Bảo lưu");
        long totalnghihoc = this.sinhVienService.countSinhvienByTrangthai("Nghỉ học");

        model.addAttribute("sinhvienđanghoc", totaldanghoc);
        model.addAttribute("sinhvienbaoluu", totalbaoluu);
        model.addAttribute("sinhviennghihoc", totalnghihoc);

        return "admin/sinh-vien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/sinhvien/create
    // Hiển thị form tạo mới tài khoản sinh viên
    // -------------------------------------------------------------------------
    @GetMapping("admin/sinhvien/create")
    public String getcreatesinhvien(Model model) {
        model.addAttribute("sinhvien", new SinhVien());
        // Load danh sách lớp hành chính để gán lớp trực thuộc cho sinh viên
        List<LopHanhChinh> listLop = this.lopHanhChinhService.findlophochanhchinh();
        model.addAttribute("listLop", listLop);
        //
        return "layout/sinhvien/create-sv";
    }

    // -------------------------------------------------------------------------
    // POST /admin/sinhvien/create
    // Xử lý lưu thông tin tài khoản sinh viên mới, kiểm tra trùng lặp mã sinh viên
    // -------------------------------------------------------------------------
    @PostMapping("/admin/sinhvien/create")
    //
    public String postcreatesinhvien(
            @Valid @ModelAttribute("sinhvien") SinhVien createsinhvien,
            BindingResult bindingResult,
            @RequestParam("lopHanhChinh") int lopId,
            Model model) {

        // Kiểm tra tính duy nhất của Mã sinh viên trong DB
        if (this.sinhVienService.checkMaSVExists(createsinhvien.getMaSV())) {
            bindingResult.rejectValue("maSV", "error.sinhvien", "Mã sinh viên này đã tồn tại trên hệ thống!");
        }

        // Nếu có lỗi validation hoặc lỗi logic, nạp lại danh sách lớp và trả về form
        if (bindingResult.hasErrors()) {
            model.addAttribute("listLop", lopHanhChinhService.findlophochanhchinh());
            //
            return "layout/sinhvien/create-sv";
        }

        // Gán lớp hành chính đã chọn và thực hiện lưu sinh viên
        LopHanhChinh lop = this.lopHanhChinhService.findById(lopId);
        createsinhvien.setLopHanhChinh(lop);
        this.sinhVienService.createStudent(createsinhvien);

        return "redirect:/admin/sinhvien";
    }

    // -------------------------------------------------------------------------
    // POST /admin/sinhvien/delete/{id}
    // Xóa một sinh viên khỏi hệ thống dựa vào ID
    // -------------------------------------------------------------------------
    @PostMapping("/admin/sinhvien/delete/{id}")
    public String xoaSinhVien(@PathVariable("id") int id) {
        this.sinhVienService.deletesinhvienById(id);
        return "redirect:/admin/sinhvien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/sinhvien/update/{id}
    // Hiển thị form cập nhật thông tin chi tiết sinh viên
    // -------------------------------------------------------------------------
    @GetMapping("/admin/sinhvien/update/{id}")
    public String getupdatesinhvien(Model model, @PathVariable("id") int id) {
        SinhVien updatesinhvien = this.sinhVienService.findSinhVienById(id);
        model.addAttribute("sinhvien", updatesinhvien);
        model.addAttribute("listLop", lopHanhChinhService.findlophochanhchinh());
        return "layout/sinhvien/update";
    }

    // -------------------------------------------------------------------------
    // POST /admin/sinhvien/update
    // Xử lý cập nhật thông tin sinh viên, kiểm tra validation đầu vào
    // -------------------------------------------------------------------------
    @PostMapping("/admin/sinhvien/update")
    //
    public String postUpdatesinhvien(
            @Valid @ModelAttribute("sinhvien") SinhVien updatesinhvien,
            BindingResult bindingResult,
            @RequestParam("lopHanhChinh") int lopId,
            Model model) {

        // Nạp lại danh sách lớp và trả về view nếu có lỗi validation đầu vào
        if (bindingResult.hasErrors()) {
            model.addAttribute("listLop", lopHanhChinhService.findlophochanhchinh());
            //
            return "layout/sinhvien/update";
        }

        // Gán lớp và cập nhật thông tin sinh viên vào cơ sở dữ liệu
        LopHanhChinh lop = this.lopHanhChinhService.findById(lopId);
        updatesinhvien.setLopHanhChinh(lop);
        this.sinhVienService.updateSinhVien(updatesinhvien);

        return "redirect:/admin/sinhvien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/nhanvien
    // Hiển thị danh sách nhân viên/giảng viên và đếm số lượng theo trạng thái
    // -------------------------------------------------------------------------
    @GetMapping("/admin/nhanvien")
    //
    public String showgiangvien(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        // Tìm kiếm giảng viên/nhân viên theo từ khóa (Mã NV hoặc Họ Tên)
        List<Nhanvien> NhanVien = this.nhanvienService.fetcNhanvien(keyword);
        model.addAttribute("keyword", keyword);
        //
        model.addAttribute("NhanVien", NhanVien);

        // Đếm số lượng nhân viên theo các trạng thái công tác khác nhau
        Long totaldangday = this.nhanvienService.countNhanVienByTrangThai("Đang giảng dạy");
        model.addAttribute("totaldangday", totaldangday);
        //

        long totalcongtac = this.nhanvienService.countNhanVienByTrangThai("Đang công tác");
        model.addAttribute("totalcongtac", totalcongtac);

        long totalnghihuu = this.nhanvienService.countNhanVienByTrangThai("Nghỉ hưu");
        long totalthoiviec = this.nhanvienService.countNhanVienByTrangThai("Thôi việc");
        long totalnghihuu_thoiviec = totalnghihuu + totalthoiviec;

        model.addAttribute("totalnghihuu_thoiviec", totalnghihuu_thoiviec);
        long sumnhanvien = this.nhanvienService.countNhanvien();
        model.addAttribute("sumnhanvien", sumnhanvien);
        return "admin/nhan-vien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/nhanvien/create
    // Hiển thị form tạo mới tài khoản giảng viên/nhân viên
    // -------------------------------------------------------------------------
    @GetMapping("/admin/nhanvien/create")
    public String getcreatenhanvien(Model model) {
        model.addAttribute("nhanvien", new Nhanvien());
        // Load danh sách khoa để gán khoa trực thuộc cho nhân viên
        List<Khoa> listkhoa = this.khoaService.countkhoa();
        model.addAttribute("listkhoa", listkhoa);
        return ("layout/nhanvien/create");
    }

    // -------------------------------------------------------------------------
    // POST /admin/nhanvien/create
    // Xử lý tạo mới tài khoản giảng viên/nhân viên
    // -------------------------------------------------------------------------
    @PostMapping("/admin/nhanvien/create")
    public String postcreatenhanvien(@Valid @ModelAttribute("nhanvien") Nhanvien createnhanvien,
            BindingResult bindingResult, Model model, @RequestParam("khoa") int khoaId) {
        // Kiểm tra xem Mã nhân viên đã tồn tại chưa
        if (this.nhanvienService.checkMaNVExists(createnhanvien.getMaNV())) {
            bindingResult.rejectValue("maNV", "error.sinhvien", "Mã nhân viên này đã tồn tại trên hệ thống!");
        }
        // Kiểm tra xem Email đã tồn tại trên hệ thống chưa
        if (this.nhanvienService.checkEmailExists(createnhanvien.getEmail())) {
            bindingResult.rejectValue("email", "error.sinhvien", "Email nhân viên này đã tồn tại trên hệ thống!");
        }

        // Trả lại form nếu có lỗi validation nhập liệu hoặc lỗi trùng khóa
        if (bindingResult.hasErrors()) {
            model.addAttribute("listkhoa", khoaService.countkhoa());
            return "layout/nhanvien/create";
        }

        // Gán khoa và lưu nhân viên
        Khoa khoa = this.khoaService.findById(khoaId);
        createnhanvien.setKhoa(khoa);

        this.nhanvienService.createnhanvien(createnhanvien);
        return "redirect:/admin/nhanvien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/nhanvien/update/{id}
    // Hiển thị form cập nhật thông tin nhân viên
    // -------------------------------------------------------------------------
    @GetMapping("/admin/nhanvien/update/{id}")
    public String getupdatenhanvien(Model model, @PathVariable("id") int id) {
        Nhanvien upNhanvien = this.nhanvienService.findNhanViennById(id);
        model.addAttribute("nhanvien", upNhanvien);
        List<Khoa> listkhoa = this.khoaService.countkhoa();
        model.addAttribute("listkhoa", listkhoa);
        return ("layout/nhanvien/update");
    }

    // -------------------------------------------------------------------------
    // POST /admin/nhanvien/update
    // Xử lý cập nhật thông tin nhân viên, kiểm tra validation đầu vào
    // -------------------------------------------------------------------------
    @PostMapping("/admin/nhanvien/update")
    public String postUpdateNhanvien(
            //
            @Valid @ModelAttribute("nhanvien") Nhanvien updateNhanvien,
            BindingResult bindingResult,
            @RequestParam("khoaid") int khoaId,
            Model model) {

        // Trả về view cập nhật nếu có lỗi validation đầu vào
        if (bindingResult.hasErrors()) {
            model.addAttribute("listkhoa", this.khoaService.countkhoa());
            return "layout/nhanvien/update";
        }

        // Gán khoa trực thuộc và thực hiện cập nhật
        Khoa khoa = this.khoaService.findById(khoaId);
        updateNhanvien.setKhoa(khoa);
        this.nhanvienService.updatenhanvien(updateNhanvien);

        return "redirect:/admin/nhanvien";
    }

    // -------------------------------------------------------------------------
    // POST /admin/nhanvien/delete/{id}
    // Xóa tài khoản nhân viên dựa theo ID
    // -------------------------------------------------------------------------
    @PostMapping("/admin/nhanvien/delete/{id}")
    public String xoanhanvien(@PathVariable("id") int id) {
        this.nhanvienService.deletenhanvienById(id);
        return "redirect:/admin/nhanvien";
    }

    // -------------------------------------------------------------------------
    // GET /admin/khoa
    // Hiển thị danh sách các khoa trực thuộc và đếm số lượng sinh viên, số lớp của
    // từng khoa
    // -------------------------------------------------------------------------
    @GetMapping("/admin/khoa")
    //
    public String danhSachKhoa(Model model,
            @RequestParam(value = "keyword", required = false) String keyword) {
        // Tìm kiếm các khoa theo từ khóa
        List<Khoa> listKhoa = this.khoaService.searchKhoa(keyword);
        model.addAttribute("keyword", keyword);

        // Tạo Map lưu số lượng sinh viên và số lớp hành chính tương ứng của mỗi khoa
        Map<String, Long> mapSoSinhVien = new HashMap<>();
        Map<String, Long> mapSoLop = new HashMap<>();
        //

        for (Khoa k : listKhoa) {
            mapSoSinhVien.put(String.valueOf(k.getId()), this.sinhVienService.countSinhVienByKhoa(k.getId()));
            mapSoLop.put(String.valueOf(k.getId()), this.lopHanhChinhService.countLopByKhoa(k.getId()));
        }

        model.addAttribute("listkhoa", listKhoa);
        model.addAttribute("mapSoSinhVien", mapSoSinhVien);
        model.addAttribute("mapSoLop", mapSoLop);

        // Đưa các thông số tổng quan chung vào Model
        long tongkhoa = this.khoaService.counttotalkhoa();
        model.addAttribute("tongkhoa", tongkhoa);

        long tonglop = this.lopHanhChinhService.counttotallop();
        model.addAttribute("tonglop", tonglop);

        long total = this.sinhVienService.countTotalSinhVien();
        model.addAttribute("tongsinhvien", total);

        return "admin/Khoa";
    }

    // -------------------------------------------------------------------------
    // GET /admin/khoa/create
    // Hiển thị form thêm mới một khoa trực thuộc
    // -------------------------------------------------------------------------
    @GetMapping("/admin/khoa/create")
    public String getcreatekhoa(Model model) {
        model.addAttribute("khoa", new Khoa());
        // Load danh sách nhân viên để chọn Trưởng khoa
        model.addAttribute("danhSachNhanVien", nhanvienService.fetcNhanvien(null));
        return ("layout/khoa/create");
    }

    // -------------------------------------------------------------------------
    // POST /admin/khoa/create
    // Xử lý lưu thông tin khoa mới, kiểm tra trùng mã khoa
    // -------------------------------------------------------------------------
    @PostMapping("/admin/khoa/create")
    public String postcreatenhanvien(@Valid @ModelAttribute("khoa") Khoa createkhoa, Model model,
            BindingResult bindingResult) {
        // Kiểm tra tính duy nhất của mã khoa
        if (this.khoaService.checkMaKhoaExists(createkhoa.getMaKhoa())) {
            bindingResult.rejectValue("maKhoa", "error.khoa", "Mã khoa này đã tồn tại trên hệ thống!");
        }

        // Trả lại form nếu có lỗi nhập liệu hoặc lỗi trùng mã khoa
        if (bindingResult.hasErrors()) {
            return "layout/khoa/create";
        }

        this.khoaService.createkhoa(createkhoa);
        return ("redirect:/admin/khoa");
    }

    // -------------------------------------------------------------------------
    // GET /admin/khoa/update/{id}
    // Hiển thị form cập nhật thông tin khoa
    // -------------------------------------------------------------------------
    @GetMapping("/admin/khoa/update/{id}")
    public String getupdatekhoa(Model model, @PathVariable("id") int id) {
        Khoa updatekhoa = this.khoaService.findKhoaById(id);
        model.addAttribute("khoa", updatekhoa);
        // Load danh sách nhân viên giảng viên để chọn lại Trưởng khoa
        model.addAttribute("danhSachNhanVien", nhanvienService.fetcNhanvien(null));
        return "layout/khoa/update";
    }

    // -------------------------------------------------------------------------
    // POST /admin/khoa/update
    // Xử lý cập nhật thông tin khoa, kiểm tra validation đầu vào
    // -------------------------------------------------------------------------
    @PostMapping("/admin/khoa/update")
    public String postUpdatekhoa(
            @Valid @ModelAttribute("khoa") Khoa updatekKhoa,
            BindingResult bindingResult,
            Model model) {

        // Trả lại view sửa nếu có lỗi validation đầu vào
        if (bindingResult.hasErrors()) {
            return "layout/sinhvien/update";
        }

        this.khoaService.updatekhoa(updatekKhoa);
        return "redirect:/admin/khoa";
    }

    // -------------------------------------------------------------------------
    // POST /admin/khoa/delete/{id}
    // Xóa một khoa trực thuộc hệ thống theo ID
    // -------------------------------------------------------------------------
    @PostMapping("/admin/khoa/delete/{id}")
    public String xoakhoa(@PathVariable("id") int id) {
        this.khoaService.deletekhoaById(id);
        return "redirect:/admin/khoa";
    }

    // -------------------------------------------------------------------------
    // GET /admin/trangcanhan
    // Hiển thị hồ sơ cá nhân của Quản trị viên (Admin)
    // -------------------------------------------------------------------------
    @GetMapping("/admin/trangcanhan")
    public String trangCanNhanAdmin(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Nhanvien nv = nhanvienService.getNhanvienByEmail(email);

        UpdateProfileDTO dto = new UpdateProfileDTO();
        dto.setSdt(nv.getSdt());
        dto.setDiaChi(nv.getDiaChi());

        model.addAttribute("nhanvien", nv);
        model.addAttribute("updateProfileDTO", dto);

        return "admin/trang-ca-nhan";
    }

    // -------------------------------------------------------------------------
    // POST /admin/trangcanhan/capnhat
    // Cập nhật số điện thoại và địa chỉ liên hệ của Quản trị viên (Admin)
    // -------------------------------------------------------------------------
    @PostMapping("/admin/trangcanhan/capnhat")
    public String capNhatAdmin(
            @Valid @ModelAttribute("updateProfileDTO") UpdateProfileDTO dto,
            //
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Nhanvien nv = nhanvienService.getNhanvienByEmail(email);

        if (result.hasErrors()) {
            model.addAttribute("nhanvien", nv);
            model.addAttribute("updateProfileDTO", dto);
            model.addAttribute("showModal", true);
            return "admin/trang-ca-nhan";
        }

        nhanvienService.capNhatThongTin(email, dto);
        redirectAttributes.addFlashAttribute("successMsg", "Cập nhật thông tin thành công!");
        return "redirect:/admin/trangcanhan";
    }

}
