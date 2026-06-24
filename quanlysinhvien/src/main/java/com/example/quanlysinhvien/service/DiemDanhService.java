package com.example.quanlysinhvien.service;

import java.time.LocalDate;
import java.util.List;
import com.example.quanlysinhvien.model.DiemDanh;

public interface DiemDanhService {
    List<DiemDanh> getAttendanceForStudent(int sinhVienId);
    
    List<DiemDanh> getAttendanceForClass(int lopHocPhanId);
    
    List<DiemDanh> getAttendanceForClassAndDate(int lopHocPhanId, LocalDate ngayHoc);
    
    void saveAttendance(int sinhVienId, int lopHocPhanId, LocalDate ngayHoc, String trangThai, String ghiChu);
}
