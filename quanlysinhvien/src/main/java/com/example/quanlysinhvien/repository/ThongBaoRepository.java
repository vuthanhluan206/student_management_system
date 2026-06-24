package com.example.quanlysinhvien.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.quanlysinhvien.model.ThongBao;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    
    @Query("SELECT t FROM ThongBao t WHERE t.sinhVien.id = :sinhVienId OR t.sinhVien IS NULL ORDER BY t.ngayTao DESC")
    List<ThongBao> findBySinhVienOrBroadcast(@Param("sinhVienId") int sinhVienId);
    
    @Query("SELECT COUNT(t) FROM ThongBao t WHERE (t.sinhVien.id = :sinhVienId OR t.sinhVien IS NULL) AND t.daDoc = false")
    long countUnreadNotifications(@Param("sinhVienId") int sinhVienId);

    List<ThongBao> findTop5ByOrderByNgayTaoDesc();
}
