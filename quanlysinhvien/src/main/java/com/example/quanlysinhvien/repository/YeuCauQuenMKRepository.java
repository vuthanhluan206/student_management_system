package com.example.quanlysinhvien.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.quanlysinhvien.model.YeuCauQuenMK;

public interface YeuCauQuenMKRepository extends JpaRepository<YeuCauQuenMK, Integer> {

    // Tìm kiếm các yêu cầu quên mật khẩu lọc theo trạng thái và sắp xếp thời gian gửi mới nhất
    List<YeuCauQuenMK> findByTrangThaiOrderByThoiGianGuiDesc(String trangThai);

    java.util.Optional<YeuCauQuenMK> findFirstByMaSVAndTrangThaiOrderByThoiGianGuiDesc(String maSV, String trangThai);
}
