package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.LopHocPhan;

import java.util.List;
import java.util.Set;

public interface DangKyHocPhanService {

    // Get all course classes by semester and academic year
    List<LopHocPhan> getDanhSachLop(Integer hocKy, String namHoc);

    // Get set of class IDs that the current student registered
    Set<Integer> getIdLopDaDangKy(Integer hocKy, String namHoc);

    // Count current size of a class
    int getSiSoHienTai(int lopId);

    // Register course class
    void dangKy(int lopHocPhanId);

    // Cancel course class registration
    void huyDangKy(int lopHocPhanId);

    // Calculate total registered credits in the semester
    int getTongTinChi(Integer hocKy, String namHoc);
}
