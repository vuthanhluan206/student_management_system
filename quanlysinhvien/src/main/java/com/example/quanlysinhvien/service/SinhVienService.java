package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.dto.KhoaPhanTramDTO;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@Service
public class SinhVienService {

    private final SinhVienRepository sinhVienRepository;
    private final PasswordEncoder passwordEncoder;

    public SinhVienService(SinhVienRepository sinhVienRepository, PasswordEncoder passwordEncoder) {
        this.sinhVienRepository = sinhVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public long countTotalSinhVien() {
        return this.sinhVienRepository.count();
    }

    public Long countSinhvienByTrangthai(String trangThai) {
        return this.sinhVienRepository.countByTrangThai(trangThai);
    }

    public List<SinhVien> fetchSinhVien(String keyword) {
        List<SinhVien> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            list = this.sinhVienRepository.searchByNameOrId(keyword.trim());
        } else {
            list = this.sinhVienRepository.findAll();
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((s1, s2) -> collator.compare(s1.getHoTen(), s2.getHoTen()));
        return list;
    }

    public List<SinhVien> fetchStudents() {
        List<SinhVien> studentList = this.sinhVienRepository.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        studentList.sort((s1, s2) -> collator.compare(s1.getHoTen(), s2.getHoTen()));
        return studentList;
    }

    public void createStudent(SinhVien sinhvien) {
        sinhvien.setPassword(passwordEncoder.encode(sinhvien.getPassword()));
        this.sinhVienRepository.save(sinhvien);
    }

    public boolean checkMaSVExists(String maSV) {
        return this.sinhVienRepository.existsByMaSV(maSV);
    }

    public void deletesinhvienById(int id) {
        this.sinhVienRepository.deleteById(id);
    }

    public SinhVien findSinhVienById(int id) {
        Optional<SinhVien> updatesinhvien = this.sinhVienRepository.findById(id);
        return updatesinhvien.orElseThrow(() -> new RuntimeException("Student not found with ID: " + id));
    }

    public void updateSinhVien(SinhVien inputSinhVien) {
        Optional<SinhVien> svOptional = this.sinhVienRepository.findById(inputSinhVien.getId());

        if (svOptional.isPresent()) {
            SinhVien currentSV = svOptional.get();

            currentSV.setHoTen(inputSinhVien.getHoTen());
            currentSV.setNgaySinh(inputSinhVien.getNgaySinh());
            currentSV.setGioiTinh(inputSinhVien.getGioiTinh());
            currentSV.setSdt(inputSinhVien.getSdt());
            currentSV.setEmail(inputSinhVien.getEmail());
            currentSV.setDiaChi(inputSinhVien.getDiaChi());
            currentSV.setTrangThai(inputSinhVien.getTrangThai());
            if (inputSinhVien.getPassword() != null && !inputSinhVien.getPassword().isEmpty()) {
                currentSV.setPassword(passwordEncoder.encode(inputSinhVien.getPassword()));
            }

            currentSV.setLopHanhChinh(inputSinhVien.getLopHanhChinh());
            this.sinhVienRepository.save(currentSV);
        }
    }

    public long countSinhVienByKhoa(int khoaId) {
        return this.sinhVienRepository.countByKhoaId(khoaId);
    }

    public List<KhoaPhanTramDTO> getPhanTramTheoKhoa() {
        List<KhoaPhanTramDTO> list = sinhVienRepository.demSinhVienTheoKhoa();

        long tongSV = list.stream()
                .mapToLong(KhoaPhanTramDTO::getSoSinhVien)
                .sum();

        if (tongSV == 0)
            return list;

        list.forEach(k -> {
            double phanTram = (k.getSoSinhVien() * 100.0) / tongSV;
            k.setPhanTram(Math.round(phanTram * 10.0) / 10.0);
        });

        return list;
    }

    private Double cachedTyLeTotNghiep = null;

    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 * * * *") // Runs every hour
    @jakarta.transaction.Transactional
    public void refreshCachedTyLeTotNghiep() {
        System.out.println("[SCHEDULED TASK] >>> Updating cached graduation rate...");
        long tongSV = sinhVienRepository.count();
        if (tongSV == 0) {
            cachedTyLeTotNghiep = 0.0;
            return;
        }

        long soTotNghiep = sinhVienRepository.countByTrangThai("Tốt nghiệp");
        double tyLe = (soTotNghiep * 100.0) / tongSV;
        cachedTyLeTotNghiep = Math.round(tyLe * 10.0) / 10.0;
        System.out.println("[SCHEDULED TASK] >>> Cache updated successfully! Graduation rate: " + cachedTyLeTotNghiep + "%");
    }

    public Double getTyLeTotNghiep() {
        if (cachedTyLeTotNghiep == null) {
            refreshCachedTyLeTotNghiep();
        }
        return cachedTyLeTotNghiep;
    }

    public List<SinhVien> getSinhVienNguyCo() {
        List<SinhVien> list = sinhVienRepository.findAll();
        List<SinhVien> nguyCo = new java.util.ArrayList<>();
        for (SinhVien sv : list) {
            float sum = 0;
            int count = 0;
            if (sv.getDanhSachKetQuaHocTap() != null) {
                for (com.example.quanlysinhvien.model.KetQuaHocTap kq : sv.getDanhSachKetQuaHocTap()) {
                    if (kq.getDiemTongKet() != null) {
                        sum += kq.getDiemTongKet();
                        count++;
                    }
                }
            }
            float gpa = count > 0 ? (sum / count) : 0.0f;
            if (count > 0 && gpa < 5.0f) {
                nguyCo.add(sv);
            }
        }
        return nguyCo;
    }
}
