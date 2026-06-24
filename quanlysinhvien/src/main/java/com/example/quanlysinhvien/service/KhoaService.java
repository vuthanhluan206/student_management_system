package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.Khoa;
import com.example.quanlysinhvien.repository.KhoaRepository;

@Service
@SuppressWarnings("null")
public class KhoaService {
    private final KhoaRepository khoaRepository;

    public KhoaService(KhoaRepository khoaRepository) {
        this.khoaRepository = khoaRepository;
    }

    public List<Khoa> countkhoa() {
        List<Khoa> listkhoa = this.khoaRepository.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        listkhoa.sort((k1, k2) -> collator.compare(k1.getTenKhoa(), k2.getTenKhoa()));
        return listkhoa;
    }

    public long counttotalkhoa() {
        return this.khoaRepository.count();
    }

    public Khoa findById(int id) {
        return this.khoaRepository.findById(id).orElse(null);
    }

    public void createkhoa(Khoa khoa) {
        this.khoaRepository.save(khoa);
    }

    public boolean checkMaKhoaExists(String maKhoa) {
        return this.khoaRepository.existsByMaKhoa(maKhoa);
    }

    public Khoa findKhoaById(int id) {
        Optional<Khoa> updatekhoa = this.khoaRepository.findById(id);
        return updatekhoa.get();
    }

    public void deletekhoaById(int id) {
        this.khoaRepository.deleteById(id);
    }

    public void updatekhoa(Khoa inputKhoa) {
        // 1. Find the current faculty in DB by ID
        Optional<Khoa> khoaOptional = this.khoaRepository.findById(inputKhoa.getId());

        if (khoaOptional.isPresent()) {
            Khoa currentKhoa = khoaOptional.get();

            // 2. Update basic info
            // Note: maKhoa is unique, usually editing is not allowed in UI. But if allowed, update it:
            currentKhoa.setMaKhoa(inputKhoa.getMaKhoa());

            currentKhoa.setTenKhoa(inputKhoa.getTenKhoa());
            currentKhoa.setNamThanhLap(inputKhoa.getNamThanhLap());
            currentKhoa.setThongTinLienHe(inputKhoa.getThongTinLienHe());
            currentKhoa.setTruongKhoa(inputKhoa.getTruongKhoa());
            currentKhoa.setTrangThai(inputKhoa.getTrangThai());

            // 3. Save to database
            this.khoaRepository.save(currentKhoa);
        }
    }

    public List<Khoa> searchKhoa(String keyword) {
        List<Khoa> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            list = khoaRepository.searchByKeyword(keyword.trim());
        } else {
            list = khoaRepository.findAll();
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((k1, k2) -> collator.compare(k1.getTenKhoa(), k2.getTenKhoa()));
        return list;
    }

}
