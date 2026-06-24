package com.example.quanlysinhvien.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;
import com.example.quanlysinhvien.repository.NhanvienRepository;

@Service
public class NhanvienService {
    private final NhanvienRepository nhanvienRepository;
    private final PasswordEncoder passwordEncoder;

    public NhanvienService(NhanvienRepository nhanvienRepository, PasswordEncoder passwordEncoder) {
        this.nhanvienRepository = nhanvienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Nhanvien> fetcNhanvien(String keyword) {
        List<Nhanvien> list;
        if (keyword != null && !keyword.trim().isEmpty()) {
            list = this.nhanvienRepository.searchNhanVien(keyword.trim());
        } else {
            list = this.nhanvienRepository.findAll();
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((n1, n2) -> collator.compare(n1.getTenNV(), n2.getTenNV()));
        return list;
    }

    public Long countNhanVienByTrangThai(String trangThai) {
        return this.nhanvienRepository.countByTrangThai(trangThai);
    }

    public long countNhanvien() {
        return this.nhanvienRepository.count();

    }

    public void createnhanvien(Nhanvien nhanvien) {
        nhanvien.setPassword(passwordEncoder.encode(nhanvien.getPassword()));
        this.nhanvienRepository.save(nhanvien);
    }

    public boolean checkMaNVExists(String maNV) {
        return this.nhanvienRepository.existsByMaNV(maNV);
    }

    public boolean checkEmailExists(String email) {
        return this.nhanvienRepository.existsByEmail(email);
    }

    public void updatenhanvien(Nhanvien inputnhanvien) {
        // 1. Find the current staff member in the DB using Optional as standard
        Optional<Nhanvien> nvOptional = this.nhanvienRepository.findById(inputnhanvien.getId());

        if (nvOptional.isPresent()) {
            Nhanvien currentNV = nvOptional.get();

            // 2. Update information (usually maNV is not updated because it is unique and fixed)
            currentNV.setMaNV(inputnhanvien.getMaNV());

            // Update remaining fields
            currentNV.setTenNV(inputnhanvien.getTenNV());
            currentNV.setNgaySinh(inputnhanvien.getNgaySinh());
            currentNV.setGioiTinh(inputnhanvien.getGioiTinh());
            currentNV.setDiaChi(inputnhanvien.getDiaChi());
            currentNV.setSdt(inputnhanvien.getSdt());
            currentNV.setEmail(inputnhanvien.getEmail());
            currentNV.setHocVi(inputnhanvien.getHocVi());
            currentNV.setChucVu(inputnhanvien.getChucVu());
            currentNV.setTrangThai(inputnhanvien.getTrangThai());

            // Password handling: only update if the user has entered a new password in the update form
            if (inputnhanvien.getPassword() != null && !inputnhanvien.getPassword().isEmpty()) {
                currentNV.setPassword(passwordEncoder.encode(inputnhanvien.getPassword()));
            }

            // 3. Make sure to update the Department (Khoa) relation as well
            currentNV.setKhoa(inputnhanvien.getKhoa());

            // 4. Save (only call nhanvienRepository once)
            this.nhanvienRepository.save(currentNV);
        }
    }

    public Nhanvien findNhanViennById(int id) {
        Optional<Nhanvien> updatenhanvien = this.nhanvienRepository.findById(id);
        return updatenhanvien.get();
    }

    public void deletenhanvienById(int id) {
        this.nhanvienRepository.deleteById(id);
    }

    // For staff profile update

    public Nhanvien getNhanvienByEmail(String email) {
        return nhanvienRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Lecturer/Employee not found: " + email));
    }

    public String getTenNVByEmail(String email) {
        return nhanvienRepository.findByEmail(email)
                .map(Nhanvien::getTenNV)
                .orElse("Unknown");
    }

    public void capNhatThongTin(String email, UpdateProfileDTO dto) {
        Nhanvien nv = getNhanvienByEmail(email);
        nv.setSdt(dto.getSdt());
        nv.setDiaChi(dto.getDiaChi());
        nhanvienRepository.save(nv);
    }
}
