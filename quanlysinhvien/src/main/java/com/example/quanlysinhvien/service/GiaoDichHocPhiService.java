package com.example.quanlysinhvien.service;

import java.util.List;
import com.example.quanlysinhvien.model.GiaoDichHocPhi;

public interface GiaoDichHocPhiService {
    List<GiaoDichHocPhi> getHistoryForStudent(int sinhVienId);
    
    double getTongHocPhiCuaSinhVien(int sinhVienId);
    
    double getHocPhiDaDongCuaSinhVien(int sinhVienId);
    
    double getHocPhiConNoCuaSinhVien(int sinhVienId);
    
    GiaoDichHocPhi taoYeuCauThanhToan(int sinhVienId, double soTien, String phuongThuc, String noiDung);
    
    void xacNhanThanhToan(String maGiaoDich, String trangThai);
    
    List<GiaoDichHocPhi> getAllTransactions();
}
