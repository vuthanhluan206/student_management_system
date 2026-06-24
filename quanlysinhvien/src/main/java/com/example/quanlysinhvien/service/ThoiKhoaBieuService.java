package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ThoiKhoaBieuService {

    private final KetQuaHocTapRepository ketQuaHocTapRepository;

    public ThoiKhoaBieuService(KetQuaHocTapRepository ketQuaHocTapRepository) {
        this.ketQuaHocTapRepository = ketQuaHocTapRepository;
    }

    // Get detailed schedule of student by semester and academic year
    // The result returned is a Map grouping the course classes by day of the week (from Monday = 2 to Sunday = 8)
    public Map<Integer, List<LopHocPhan>> getLichHocBySinhVien(int svId, Integer hocKy, String namHoc) {
        Map<Integer, List<LopHocPhan>> lichHoc = new TreeMap<>();
        
        // Initialize empty list for days from Monday (2) to Sunday (8)
        for (int i = 2; i <= 8; i++) {
            lichHoc.put(i, new ArrayList<>());
        }

        // Get all study registration results of the student in the selected semester
        List<KetQuaHocTap> ketQua = ketQuaHocTapRepository
                .findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(svId, hocKy, namHoc);

        // Loop through each result to assign the course class to the corresponding day
        for (KetQuaHocTap kq : ketQua) {
            LopHocPhan lop = kq.getLopHocPhan();
            Integer thu = lop.getThuTrongTuan();
            // Supports scheduling from Monday (2) to Sunday (8)
            if (thu != null && thu >= 2 && thu <= 8) {
                lichHoc.get(thu).add(lop);
            }
        }

        return lichHoc;
    }
}
