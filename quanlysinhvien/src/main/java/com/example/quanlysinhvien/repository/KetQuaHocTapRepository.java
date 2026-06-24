package com.example.quanlysinhvien.repository;

import com.example.quanlysinhvien.model.KetQuaHocTap;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KetQuaHocTapRepository extends JpaRepository<KetQuaHocTap, Integer> {

        // Check if student has registered for this class
        Optional<KetQuaHocTap> findBySinhVien_IdAndLopHocPhan_Id(int sinhVienId, int lopHocPhanId);

        // Get list of classes registered by student
        List<KetQuaHocTap> findBySinhVien_Id(int sinhVienId);

        // Get list of classes registered by student by semester and academic year
        List<KetQuaHocTap> findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(
                        int sinhVienId, Integer hocKy, String namHoc);

        @Query("SELECT b FROM KetQuaHocTap b JOIN FETCH b.sinhVien sv " +
                        "WHERE b.lopHocPhan.id = :idLop ORDER BY sv.hoTen")
        List<KetQuaHocTap> findByLopHocPhanId(@Param("idLop") int idLop);

        // Check if student already has a row in this class
        Optional<KetQuaHocTap> findByLopHocPhanIdAndSinhVienId(int idLop, int idSV);

        @Query("SELECT new com.example.quanlysinhvien.dto.KhoaGPADTO(k.tenKhoa, AVG(b.diemTongKet)) " +
                        "FROM KetQuaHocTap b " +
                        "JOIN b.sinhVien sv " +
                        "JOIN sv.lopHanhChinh lhc " +
                        "JOIN lhc.nganh n " +
                        "JOIN n.khoa k " +
                        "WHERE b.diemTongKet IS NOT NULL " +
                        "GROUP BY k.id, k.tenKhoa")
        List<com.example.quanlysinhvien.dto.KhoaGPADTO> getAverageGPAByFaculty();
}
