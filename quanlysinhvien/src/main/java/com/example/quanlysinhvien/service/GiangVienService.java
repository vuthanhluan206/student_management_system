package com.example.quanlysinhvien.service;

import java.util.List;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.Nhanvien;

public interface GiangVienService {
    List<LopHocPhan> getDanhSachLopPhuTrach(int idGV);

    LopHocPhan getLopById(int idLop);

    List<KetQuaHocTap> getDanhSachKetQua(int idLop);

    void luuBangDiem(int idLopHP,
            List<Integer> danhSachIdSV,
            List<Float> danhSachCC,
            List<Float> danhSachGK,
            List<Float> danhSachCK);

    Nhanvien findByEmail(String email);
}
