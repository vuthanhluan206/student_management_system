package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.Khoa;
import com.example.quanlysinhvien.model.Nganh;
import com.example.quanlysinhvien.repository.KhoaRepository;
import com.example.quanlysinhvien.repository.NganhRepository;

import jakarta.transaction.Transactional;

// NganhService.java
@Service
@Transactional
@SuppressWarnings("null")
public class NganhService {

    @Autowired
    private NganhRepository nganhRepository;

    @Autowired
    private KhoaRepository khoaRepository;

    public List<Nganh> findAll() {
        List<Nganh> list = nganhRepository.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((n1, n2) -> collator.compare(n1.getTenNganh(), n2.getTenNganh()));
        return list;
    }

    public List<Nganh> search(String keyword) {
        List<Nganh> list;
        if (keyword == null || keyword.trim().isEmpty()) {
            list = nganhRepository.findAll();
        } else {
            list = nganhRepository.searchByKeyword(keyword.trim());
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((n1, n2) -> collator.compare(n1.getTenNganh(), n2.getTenNganh()));
        return list;
    }

    public Optional<Nganh> findById(Integer id) {
        return nganhRepository.findById(id);
    }

    public void save(Nganh nganh, Integer khoaId) {
        if (khoaId != null) {
            Khoa khoa = khoaRepository.findById(khoaId)
                    .orElseThrow(() -> new RuntimeException("Faculty not found with id: " + khoaId));
            nganh.setKhoa(khoa);
        }
        nganhRepository.save(nganh);
    }

    public void update(Nganh nganh, Integer khoaId) {
        Nganh existing = nganhRepository.findById(nganh.getId())
                .orElseThrow(() -> new RuntimeException("Major not found with id: " + nganh.getId()));

        existing.setTenNganh(nganh.getTenNganh());
        existing.setTrangThai(nganh.getTrangThai());

        if (khoaId != null) {
            Khoa khoa = khoaRepository.findById(khoaId)
                    .orElseThrow(() -> new RuntimeException("Faculty not found with id: " + khoaId));
            existing.setKhoa(khoa);
        }

        nganhRepository.save(existing);
    }

    public void deleteById(Integer id) {
        nganhRepository.deleteById(id);
    }

    public long countHoatDong() {
        return nganhRepository.countByTrangThai("Đang hoạt động");
    }

    public long countTamDung() {
        return nganhRepository.countByTrangThai("Tạm dừng");
    }
}
