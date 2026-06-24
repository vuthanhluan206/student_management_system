package com.example.quanlysinhvien.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.Nhanvien;

import com.example.quanlysinhvien.repository.KetQuaHocTapRepository;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;
import com.example.quanlysinhvien.repository.NhanvienRepository;

import java.util.List;

@Service
@SuppressWarnings("null")
public class GiangVienServiceImpl implements GiangVienService {

    private final LopHocPhanRepository lopHocPhanRepo;
    private final KetQuaHocTapRepository ketQuaRepo;
    private final NhanvienRepository nhanvienRepository;

    public GiangVienServiceImpl(LopHocPhanRepository lopHocPhanRepo, NhanvienRepository nhanvienRepository,
            KetQuaHocTapRepository ketQuaRepo) {
        this.lopHocPhanRepo = lopHocPhanRepo;
        this.ketQuaRepo = ketQuaRepo;
        this.nhanvienRepository = nhanvienRepository;
    }

    // -- Assigned class list --
    @Override
    public List<LopHocPhan> getDanhSachLopPhuTrach(int idGV) {
        return lopHocPhanRepo.findByGiangVienId(idGV);
    }

    // -- Get 1 class by ID --
    @Override
    public LopHocPhan getLopById(int idLop) {
        return lopHocPhanRepo.findById(idLop)
                .orElseThrow(() -> new RuntimeException("Class not found: " + idLop));
    }

    // -- Class academic results list --
    // Loop through the existing list of results in LopHocPhan
    // Each KetQuaHocTap already has SinhVien -> no need to query SinhVien separately
    @Override
    @Transactional
    public List<KetQuaHocTap> getDanhSachKetQua(int idLop) {
        LopHocPhan lop = getLopById(idLop);

        // Iterate through danhSachKetQua (available in entity)
        for (KetQuaHocTap kq : lop.getDanhSachKetQua()) {
            // If there is no row in DB, create new (case where new student registers)
            ketQuaRepo
                    .findByLopHocPhanIdAndSinhVienId(idLop, kq.getSinhVien().getId())
                    .orElseGet(() -> {
                        KetQuaHocTap kqMoi = new KetQuaHocTap();
                        kqMoi.setLopHocPhan(lop);
                        kqMoi.setSinhVien(kq.getSinhVien());
                        return ketQuaRepo.save(kqMoi);
                    });
        }

        // Return list sorted by student name
        List<KetQuaHocTap> list = ketQuaRepo.findByLopHocPhanId(idLop);
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((k1, k2) -> collator.compare(k1.getSinhVien().getHoTen(), k2.getSinhVien().getHoTen()));
        return list;
    }

    // -- Save / update grades --
    @Override
    @Transactional
    public void luuBangDiem(int idLopHP,
            List<Integer> danhSachIdSV,
            List<Float> danhSachCC,
            List<Float> danhSachGK,
            List<Float> danhSachCK) {

        getLopById(idLopHP);

        for (int i = 0; i < danhSachIdSV.size(); i++) {
            int idSV = danhSachIdSV.get(i);
            Float cc = danhSachCC.get(i);
            Float gk = danhSachGK.get(i);
            Float ck = danhSachCK.get(i);

            // Get existing row, throw error if not found
            KetQuaHocTap kq = ketQuaRepo
                    .findByLopHocPhanIdAndSinhVienId(idLopHP, idSV)
                    .orElseThrow(() -> new RuntimeException(
                            "Cannot find study results of student ID: " + idSV));

            // Only overwrite when form submits new value (do not delete finalized grades)
            if (cc != null)
                kq.setDiemChuyenCan(cc);
            if (gk != null)
                kq.setDiemGiuaKy(gk);
            if (ck != null)
                kq.setDiemCuoiKy(ck);

            // Automatically calculate final grade + classification
            tinhDiemTongKet(kq);
            ketQuaRepo.save(kq);
        }
    }

    // -- Helper: calculate final grade + letter classification --
    private void tinhDiemTongKet(KetQuaHocTap kq) {
        if (kq.getDiemChuyenCan() == null
                || kq.getDiemGiuaKy() == null
                || kq.getDiemCuoiKy() == null)
            return; // not enough columns, skip

        float tong = kq.getDiemChuyenCan() * 0.1f
                + kq.getDiemGiuaKy() * 0.3f
                + kq.getDiemCuoiKy() * 0.6f;

        tong = Math.round(tong * 10) / 10f; // round to 1 decimal place
        kq.setDiemTongKet(tong);

        if (tong >= 9.0f) {
            kq.setDiemChu("A+");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 8.5f) {
            kq.setDiemChu("A");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 8.0f) {
            kq.setDiemChu("B+");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 7.0f) {
            kq.setDiemChu("B");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 6.5f) {
            kq.setDiemChu("C+");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 5.5f) {
            kq.setDiemChu("C");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 5.0f) {
            kq.setDiemChu("D+");
            kq.setTrangThaiQuaMon(true);
        } else if (tong >= 4.0f) {
            kq.setDiemChu("D");
            kq.setTrangThaiQuaMon(true);
        } else {
            kq.setDiemChu("F");
            kq.setTrangThaiQuaMon(false);
        }
    }

    @Override
    public Nhanvien findByEmail(String email) {
        return nhanvienRepository.findByEmail(email).orElse(null);
    }
}