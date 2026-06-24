package com.example.quanlysinhvien.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.quanlysinhvien.model.KetQuaHocTap;

@Repository
public interface KetQuaRepository extends JpaRepository<KetQuaHocTap, Integer> {

    // Get grade list by course class -> used in chitiet.html
    List<KetQuaHocTap> findByLopHocPhanId(Integer lopHocPhanId);

    // Check if student already has a grade record in the class (used when adding new)
    boolean existsBySinhVienIdAndLopHocPhanId(Integer sinhVienId, Integer lopHocPhanId);
}
