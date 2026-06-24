package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.dto.UpdateProfileDTO;

public interface SinhVienIFService {

    // Get current logged-in student info
    SinhVien getCurrentSinhVien();

    // Update profile info (only phone and address)
    void updateProfile(UpdateProfileDTO dto);

}
