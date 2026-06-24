package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class DangKyHocPhanServiceImpl implements DangKyHocPhanService {

    private final LopHocPhanRepository lopHocPhanRepository;
    private final KetQuaHocTapRepository ketQuaHocTapRepository;
    private final SinhVienIFService sinhVienService;

    public DangKyHocPhanServiceImpl(
            LopHocPhanRepository lopHocPhanRepository,
            KetQuaHocTapRepository ketQuaHocTapRepository,
            SinhVienIFService sinhVienService) {
        this.lopHocPhanRepository = lopHocPhanRepository;
        this.ketQuaHocTapRepository = ketQuaHocTapRepository;
        this.sinhVienService = sinhVienService;
    }

    @Override
    public List<LopHocPhan> getDanhSachLop(Integer hocKy, String namHoc) {
        // Use query fetch JOIN to load all details: hocPhan, giangVien, danhSachKetQua
        List<LopHocPhan> list = lopHocPhanRepository
                .findByHocKyAndNamHocWithDetails(hocKy, namHoc);

        // Ensure danhSachKetQua is not null
        for (LopHocPhan lop : list) {
            if (lop.getDanhSachKetQua() == null) {
                lop.setDanhSachKetQua(new java.util.ArrayList<>());
            }
        }
        return list;
    }

    @Override
    public Set<Integer> getIdLopDaDangKy(Integer hocKy, String namHoc) {
        SinhVien sv = sinhVienService.getCurrentSinhVien();
        List<KetQuaHocTap> daDangKy = ketQuaHocTapRepository
                .findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(
                        sv.getId(), hocKy, namHoc);

        Set<Integer> idSet = new HashSet<>();
        for (KetQuaHocTap kq : daDangKy) {
            idSet.add(kq.getLopHocPhan().getId());
        }
        return idSet;
    }

    @Override
    public int getSiSoHienTai(int lopId) {
        return lopHocPhanRepository.demSoSinhVienDangKy(lopId);
    }

    @Override
    @Transactional
    public void dangKy(int lopHocPhanId) {
        SinhVien sv = sinhVienService.getCurrentSinhVien();

        LopHocPhan lop = lopHocPhanRepository.findById(lopHocPhanId)
                .orElseThrow(() -> new RuntimeException("Course class not found!"));

        // Check if already registered
        Optional<KetQuaHocTap> daDangKy = ketQuaHocTapRepository
                .findBySinhVien_IdAndLopHocPhan_Id(sv.getId(), lopHocPhanId);
        if (daDangKy.isPresent()) {
            throw new RuntimeException("You have already registered for this class!");
        }

        // Check if seats are available
        int siSoHienTai = lopHocPhanRepository.demSoSinhVienDangKy(lopHocPhanId);
        if (lop.getSiSoToiDa() != null && siSoHienTai >= lop.getSiSoToiDa()) {
            throw new RuntimeException("The class is full, cannot register!");
        }

        KetQuaHocTap ketQua = new KetQuaHocTap();
        ketQua.setSinhVien(sv);
        ketQua.setLopHocPhan(lop);
        ketQua.setDiemChuyenCan(null);
        ketQua.setDiemGiuaKy(null);
        ketQua.setDiemCuoiKy(null);
        ketQua.setDiemTongKet(null);
        ketQua.setDiemChu(null);
        ketQua.setTrangThaiQuaMon(null);

        ketQuaHocTapRepository.save(ketQua);
    }

    @Override
    @Transactional
    public void huyDangKy(int lopHocPhanId) {
        SinhVien sv = sinhVienService.getCurrentSinhVien();

        KetQuaHocTap ketQua = ketQuaHocTapRepository
                .findBySinhVien_IdAndLopHocPhan_Id(sv.getId(), lopHocPhanId)
                .orElseThrow(() -> new RuntimeException("You have not registered for this class!"));

        if (ketQua.getDiemTongKet() != null) {
            throw new RuntimeException("Cannot cancel class that already has grades!");
        }

        ketQuaHocTapRepository.delete(ketQua);
    }

    @Override
    public int getTongTinChi(Integer hocKy, String namHoc) {
        SinhVien sv = sinhVienService.getCurrentSinhVien();
        List<KetQuaHocTap> daDangKy = ketQuaHocTapRepository
                .findBySinhVien_IdAndLopHocPhan_HocKyAndLopHocPhan_NamHoc(
                        sv.getId(), hocKy, namHoc);

        int tongTinChi = 0;
        for (KetQuaHocTap kq : daDangKy) {
            if (kq.getLopHocPhan() != null
                    && kq.getLopHocPhan().getHocPhan() != null
                    && kq.getLopHocPhan().getHocPhan().getSoTinChi() != null) {
                tongTinChi += kq.getLopHocPhan().getHocPhan().getSoTinChi();
            }
        }
        return tongTinChi;
    }
}