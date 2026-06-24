package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.LopHanhChinh;
import com.example.quanlysinhvien.model.Nganh;
import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.repository.LophanhchinhRepository;
import com.example.quanlysinhvien.repository.NganhRepository;
import com.example.quanlysinhvien.repository.NhanvienRepository;

@Service
@SuppressWarnings("null")
public class LopHanhChinhService {
    private final LophanhchinhRepository lophanhchinhRepository;

    public LopHanhChinhService(LophanhchinhRepository lophanhchinhRepository) {
        this.lophanhchinhRepository = lophanhchinhRepository;
    }

    public List<LopHanhChinh> findlophochanhchinh() {
        List<LopHanhChinh> lopHanhChinhs = this.lophanhchinhRepository.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        lopHanhChinhs.sort((l1, l2) -> collator.compare(l1.getTenLopHc(), l2.getTenLopHc()));
        return lopHanhChinhs;
    }

    public LopHanhChinh findById(int id) {
        return this.lophanhchinhRepository.findById(id).orElse(null);

    }

    public long countLopByKhoa(int khoaId) {
        return this.lophanhchinhRepository.countLopByKhoaId(khoaId);
    }

    public long counttotallop() {
        return this.lophanhchinhRepository.count();
    }

    @Autowired
    private LophanhchinhRepository lopRepository;

    @Autowired
    private NganhRepository nganhRepository;

    @Autowired
    private NhanvienRepository nhanvienRepository; // or your Nhanvien repository name

    public List<LopHanhChinh> findAll() {
        List<LopHanhChinh> list = lopRepository.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((l1, l2) -> collator.compare(l1.getTenLopHc(), l2.getTenLopHc()));
        return list;
    }

    public List<LopHanhChinh> search(String keyword) {
        List<LopHanhChinh> list;
        if (keyword == null || keyword.trim().isEmpty()) {
            list = lopRepository.findAll();
        } else {
            list = lopRepository.searchByKeyword(keyword.trim());
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((l1, l2) -> collator.compare(l1.getTenLopHc(), l2.getTenLopHc()));
        return list;
    }

    public Optional<LopHanhChinh> findById(Integer id) {
        return lopRepository.findById(id);
    }

    public void save(LopHanhChinh lop, Integer nganhId, Integer covanId) {
        if (nganhId != null) {
            Nganh nganh = nganhRepository.findById(nganhId)
                    .orElseThrow(() -> new RuntimeException("Major not found!"));
            lop.setNganh(nganh);
        }
        if (covanId != null) {
            Nhanvien coVan = nhanvienRepository.findById(covanId)
                    .orElseThrow(() -> new RuntimeException("Advisor/Lecturer not found!"));
            lop.setCoVan(coVan);
        }
        lopRepository.save(lop);
    }

    public void update(LopHanhChinh lop, Integer nganhId, Integer covanId) {
        LopHanhChinh existing = lopRepository.findById(lop.getId())
                .orElseThrow(() -> new RuntimeException("Class not found!"));

        existing.setTenLopHc(lop.getTenLopHc());
        existing.setKhoaHoc(lop.getKhoaHoc());
        existing.setTrangThai(lop.getTrangThai());

        if (nganhId != null) {
            Nganh nganh = nganhRepository.findById(nganhId)
                    .orElseThrow(() -> new RuntimeException("Major not found!"));
            existing.setNganh(nganh);
        }
        if (covanId != null) {
            Nhanvien coVan = nhanvienRepository.findById(covanId)
                    .orElseThrow(() -> new RuntimeException("Advisor/Lecturer not found!"));
            existing.setCoVan(coVan);
        }

        lopRepository.save(existing);
    }

    public void deleteById(Integer id) {
        lopRepository.deleteById(id);
    }

    public long countDangHoc() {
        return lopRepository.countByTrangThai("Đang học");
    }

    public long countDaTotNghiep() {
        return lopRepository.countByTrangThai("Đã tốt nghiệp");
    }

}
