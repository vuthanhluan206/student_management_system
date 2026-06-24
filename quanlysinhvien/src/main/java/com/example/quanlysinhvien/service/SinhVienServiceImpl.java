package com.example.quanlysinhvien.service;

import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;
import com.example.quanlysinhvien.repository.SinhVienRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.transaction.Transactional;

@Service
public class SinhVienServiceImpl implements SinhVienIFService {

    private final SinhVienRepository sinhVienRepository;

    // ===== Constructor Injection (instead of @Autowired) =====
    public SinhVienServiceImpl(SinhVienRepository sinhVienRepository) {
        this.sinhVienRepository = sinhVienRepository;
    }

    @Override
    public SinhVien getCurrentSinhVien() {
        // Get email from Spring Security (email is used as username when login)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        return sinhVienRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found: " + email));
    }

    @Override
    @Transactional
    public void updateProfile(UpdateProfileDTO dto) {
        SinhVien sv = getCurrentSinhVien();

        // Only these 2 fields are allowed to be updated
        sv.setSdt(dto.getSdt());
        sv.setDiaChi(dto.getDiaChi());

        sinhVienRepository.save(sv);
    }
}
