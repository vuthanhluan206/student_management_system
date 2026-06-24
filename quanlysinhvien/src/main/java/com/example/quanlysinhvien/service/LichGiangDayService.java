package com.example.quanlysinhvien.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;
import com.example.quanlysinhvien.repository.NhanvienRepository;

@Service
public class LichGiangDayService {

    private final LopHocPhanRepository lopHocPhanRepo;
    private final NhanvienRepository nhanvienRepo;

    public LichGiangDayService(LopHocPhanRepository lopHocPhanRepo,
            NhanvienRepository nhanvienRepo) {
        this.lopHocPhanRepo = lopHocPhanRepo;
        this.nhanvienRepo = nhanvienRepo;
    }

    private Nhanvien getNhanvienByEmail(String email) {
        return nhanvienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Lecturer/Employee not found: " + email));
    }

    // Get the teaching schedule of the lecturer by semester and academic year grouped by day of the week (including Sunday = 8)
    public Map<Integer, List<LopHocPhan>> getLichTheoThu(String email, Integer hocKy, String namHoc) {
        // Get the staff ID based on the currently logged-in email
        int id = getNhanvienByEmail(email).getId();

        // Get the list of course classes assigned to this lecturer in the corresponding semester and academic year
        List<LopHocPhan> danhSach = lopHocPhanRepo
                .findByGiangVien_IdAndHocKyAndNamHoc(id, hocKy, namHoc);

        // Group course classes by day of the week (from Monday = 2 to Sunday = 8)
        Map<Integer, List<LopHocPhan>> lichTheoThu = new LinkedHashMap<>();
        for (int thu = 2; thu <= 8; thu++) {
            lichTheoThu.put(thu, new ArrayList<>());
        }
        
        // Iterate through course classes to classify them into the correct day of the week
        for (LopHocPhan lhp : danhSach) {
            if (lhp.getThuTrongTuan() != null && lhp.getThuTrongTuan() >= 2 && lhp.getThuTrongTuan() <= 8) {
                lichTheoThu.get(lhp.getThuTrongTuan()).add(lhp);
            }
        }
        return lichTheoThu;
    }
}
