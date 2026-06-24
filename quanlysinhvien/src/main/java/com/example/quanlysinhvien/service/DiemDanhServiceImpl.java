package com.example.quanlysinhvien.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.quanlysinhvien.model.DiemDanh;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.DiemDanhRepository;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@Service
public class DiemDanhServiceImpl implements DiemDanhService {

    private final DiemDanhRepository diemDanhRepository;
    private final SinhVienRepository sinhVienRepository;
    private final LopHocPhanRepository lopHocPhanRepository;

    public DiemDanhServiceImpl(DiemDanhRepository diemDanhRepository,
                               SinhVienRepository sinhVienRepository,
                               LopHocPhanRepository lopHocPhanRepository) {
        this.diemDanhRepository = diemDanhRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.lopHocPhanRepository = lopHocPhanRepository;
    }

    @Override
    public List<DiemDanh> getAttendanceForStudent(int sinhVienId) {
        return diemDanhRepository.findBySinhVienId(sinhVienId);
    }

    @Override
    public List<DiemDanh> getAttendanceForClass(int lopHocPhanId) {
        return diemDanhRepository.findByLopHocPhanId(lopHocPhanId);
    }

    @Override
    public List<DiemDanh> getAttendanceForClassAndDate(int lopHocPhanId, LocalDate ngayHoc) {
        return diemDanhRepository.findByLopHocPhanIdAndNgayHoc(lopHocPhanId, ngayHoc);
    }

    @Override
    @Transactional
    public void saveAttendance(int sinhVienId, int lopHocPhanId, LocalDate ngayHoc, String trangThai, String ghiChu) {
        Optional<DiemDanh> existingOpt = diemDanhRepository.findBySinhVienIdAndLopHocPhanIdAndNgayHoc(sinhVienId, lopHocPhanId, ngayHoc);
        
        if (existingOpt.isPresent()) {
            DiemDanh dm = existingOpt.get();
            dm.setTrangThai(trangThai);
            dm.setGhiChu(ghiChu);
            diemDanhRepository.save(dm);
        } else {
            SinhVien sv = sinhVienRepository.findById(sinhVienId)
                    .orElseThrow(() -> new RuntimeException("Student not found with ID: " + sinhVienId));
            LopHocPhan lhp = lopHocPhanRepository.findById(lopHocPhanId)
                    .orElseThrow(() -> new RuntimeException("Course class not found with ID: " + lopHocPhanId));
            
            DiemDanh dm = new DiemDanh(sv, lhp, ngayHoc, trangThai, ghiChu);
            diemDanhRepository.save(dm);
        }
    }
}
