package com.example.quanlysinhvien.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.quanlysinhvien.model.Nganh;

public interface NganhRepository extends JpaRepository<Nganh, Integer> {
    // Search by major code or name (case insensitive)
    @Query("SELECT n FROM Nganh n WHERE " +
            "LOWER(n.maNganh) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(n.tenNganh) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Nganh> searchByKeyword(@Param("keyword") String keyword);

    // Count by status for statistics
    long countByTrangThai(String trangThai);
}
