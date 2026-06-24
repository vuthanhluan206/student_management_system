package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.repository.KetQuaRepository;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;

import jakarta.transaction.Transactional;

@Service
@SuppressWarnings("null")
public class DiemService {

    @Autowired
    private KetQuaRepository ketQuaRepository;

    @Autowired
    private LopHocPhanRepository lopHocPhanRepository;

    @Autowired
    private LichSuThaoTacService auditLogService;

    public List<LopHocPhan> getAllLopHocPhan() {
        return lopHocPhanRepository.findAll();
    }

    public Optional<LopHocPhan> getLopHocPhanById(Integer id) {
        return lopHocPhanRepository.findById(id);
    }

    public List<KetQuaHocTap> getDiemByLopHocPhan(Integer lopHocPhanId) {
        List<KetQuaHocTap> list = ketQuaRepository.findByLopHocPhanId(lopHocPhanId);
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((k1, k2) -> collator.compare(k1.getSinhVien().getHoTen(), k2.getSinhVien().getHoTen()));
        return list;
    }

    public Optional<KetQuaHocTap> getKetQuaById(Integer id) {
        return ketQuaRepository.findById(id);
    }

    @Transactional
    public KetQuaHocTap capNhatDiem(Integer id, Float cc, Float gk, Float ck) {
        KetQuaHocTap kq = ketQuaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Score record not found with ID: " + id));

        kq.setDiemChuyenCan(cc);
        kq.setDiemGiuaKy(gk);
        kq.setDiemCuoiKy(ck);

        // Only calculate summary when all 3 grade components are available
        if (cc != null && gk != null && ck != null) {
            float tongKet = cc * 0.1f + gk * 0.3f + ck * 0.6f;
            tongKet = Math.round(tongKet * 10.0f) / 10.0f; // Round to 1 decimal place
            kq.setDiemTongKet(tongKet);
            kq.setDiemChu(tinhDiemChu(tongKet));
            kq.setTrangThaiQuaMon(tongKet >= 5.0f);
        } else {
            // Incomplete grades -> clear overall result
            kq.setDiemTongKet(null);
            kq.setDiemChu(null);
            kq.setTrangThaiQuaMon(null);
        }

        auditLogService.ghiLog("Cập nhật điểm", "Diem", "Updated grade for student: " + kq.getSinhVien().getMaSV() + ", Class: " + kq.getLopHocPhan().getTenLopHP() + ", Attendance: " + cc + ", Midterm: " + gk + ", Final: " + ck);
        return ketQuaRepository.save(kq);
    }

    // ---------------------------------------------------------------
    // DELETE grade record
    // ---------------------------------------------------------------
    @Transactional
    public void xoaKetQua(Integer id) {
        Optional<KetQuaHocTap> opt = ketQuaRepository.findById(id);
        if (opt.isEmpty()) {
            throw new RuntimeException("Score record not found with ID: " + id);
        }
        KetQuaHocTap kq = opt.get();
        auditLogService.ghiLog("Xóa điểm", "Diem", "Deleted grade of student: " + kq.getSinhVien().getMaSV() + " in course: " + kq.getLopHocPhan().getTenLopHP());
        ketQuaRepository.deleteById(id);
    }

    // ---------------------------------------------------------------
    // CALCULATE LETTER GRADE based on 10-point scale
    // ---------------------------------------------------------------
    private String tinhDiemChu(float diem) {
        if (diem >= 9.0f)
            return "A+";
        if (diem >= 8.5f)
            return "A";
        if (diem >= 8.0f)
            return "B+";
        if (diem >= 7.0f)
            return "B";
        if (diem >= 6.5f)
            return "C+";
        if (diem >= 5.5f)
            return "C";
        if (diem >= 5.0f)
            return "D+";
        if (diem >= 4.0f)
            return "D";
        return "F";
    }
}

// ====
