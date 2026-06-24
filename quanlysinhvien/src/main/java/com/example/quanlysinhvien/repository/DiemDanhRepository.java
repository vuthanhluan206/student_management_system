package com.example.quanlysinhvien.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.quanlysinhvien.model.DiemDanh;

@Repository
public interface DiemDanhRepository extends JpaRepository<DiemDanh, Integer> {
    List<DiemDanh> findBySinhVienId(int sinhVienId);
    
    List<DiemDanh> findByLopHocPhanId(int lopHocPhanId);
    
    List<DiemDanh> findByLopHocPhanIdAndNgayHoc(int lopHocPhanId, LocalDate ngayHoc);
    
    Optional<DiemDanh> findBySinhVienIdAndLopHocPhanIdAndNgayHoc(int sinhVienId, int lopHocPhanId, LocalDate ngayHoc);
}
