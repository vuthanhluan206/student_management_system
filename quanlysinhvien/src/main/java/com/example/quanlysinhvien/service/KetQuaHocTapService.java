package com.example.quanlysinhvien.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class KetQuaHocTapService {

    private final KetQuaHocTapRepository ketQuaRepo;
    private final SinhVienRepository sinhVienRepo;

    public KetQuaHocTapService(KetQuaHocTapRepository ketQuaRepo, SinhVienRepository sinhVienRepo) {
        this.ketQuaRepo = ketQuaRepo;
        this.sinhVienRepo = sinhVienRepo;
    }

    private SinhVien getSinhVienByEmail(String email) {
        return sinhVienRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    public List<KetQuaHocTap> getAllKetQua(String email) {
        int id = getSinhVienByEmail(email).getId();
        return ketQuaRepo.findBySinhVien_Id(id);
    }

    public List<KetQuaHocTap> getKetQuaByHocKy(String email, Integer hocKy, String namHoc) {
        int id = getSinhVienByEmail(email).getId();
        return ketQuaRepo.findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(id, hocKy, namHoc);
    }

    // Calculate GPA on 4.0 scale (weighted by credits)
    public double tinhGPA(List<KetQuaHocTap> danhSach) {
        double tongTinChi = 0, tongDiem = 0;
        for (KetQuaHocTap kq : danhSach) {
            if (kq.getDiemTongKet() == null)
                continue;
            Integer tc = kq.getLopHocPhan().getHocPhan().getSoTinChi();
            if (tc == null || tc <= 0) continue;
            tongTinChi += tc;
            tongDiem += diemChu4(kq.getDiemTongKet()) * tc;
        }
        return tongTinChi == 0 ? 0 : Math.round((tongDiem / tongTinChi) * 100.0) / 100.0;
    }

    // Calculate average score on 10.0 scale (weighted by credits)
    public double tinhTBHe10(List<KetQuaHocTap> danhSach) {
        double tongTinChi = 0, tongDiem = 0;
        for (KetQuaHocTap kq : danhSach) {
            if (kq.getDiemTongKet() == null) continue;
            Integer tc = kq.getLopHocPhan().getHocPhan().getSoTinChi();
            if (tc == null || tc <= 0) continue;
            tongTinChi += tc;
            tongDiem += kq.getDiemTongKet() * tc;
        }
        return tongTinChi == 0 ? 0 : Math.round((tongDiem / tongTinChi) * 100.0) / 100.0;
    }

    // Total accumulated credits (passed courses only)
    public int tinhTinChiTichLuy(List<KetQuaHocTap> danhSach) {
        return danhSach.stream()
                .filter(kq -> Boolean.TRUE.equals(kq.getTrangThaiQuaMon()))
                .mapToInt(kq -> {
                    Integer tc = kq.getLopHocPhan().getHocPhan().getSoTinChi();
                    return (tc != null) ? tc : 0;
                })
                .sum();
    }

    // Classification based on GPA 4.0 scale
    public String xepLoai(double gpa) {
        if (gpa >= 3.6)
            return "Xuất sắc";
        if (gpa >= 3.2)
            return "Giỏi";
        if (gpa >= 2.5)
            return "Khá";
        if (gpa >= 2.0)
            return "Trung bình";
        return "Yếu";
    }

    // Convert grade from 10-point scale to 4.0 scale
    private double diemChu4(float diem) {
        if (diem >= 9.0)  return 4.0;
        if (diem >= 8.5)  return 3.7;
        if (diem >= 8.0)  return 3.5;
        if (diem >= 7.0)  return 3.0;
        if (diem >= 6.5)  return 2.5;
        if (diem >= 6.0)  return 2.0;
        if (diem >= 5.5)  return 1.5;
        if (diem >= 5.0)  return 1.0;
        return 0.0;
    }
}
