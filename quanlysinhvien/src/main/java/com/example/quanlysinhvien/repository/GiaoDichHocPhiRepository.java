package com.example.quanlysinhvien.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.quanlysinhvien.model.GiaoDichHocPhi;

@Repository
public interface GiaoDichHocPhiRepository extends JpaRepository<GiaoDichHocPhi, Integer> {
    List<GiaoDichHocPhi> findBySinhVienId(int sinhVienId);
    
    Optional<GiaoDichHocPhi> findByMaGiaoDich(String maGiaoDich);
}
