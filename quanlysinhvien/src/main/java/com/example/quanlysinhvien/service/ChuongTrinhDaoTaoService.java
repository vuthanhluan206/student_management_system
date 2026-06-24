package com.example.quanlysinhvien.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.quanlysinhvien.model.ChuongTrinhDaoTao;
import com.example.quanlysinhvien.model.Nganh;
import com.example.quanlysinhvien.repository.ChuongTrinhDaoTaoRepository;
import com.example.quanlysinhvien.repository.NganhRepository;

@Service
@SuppressWarnings("null")
public class ChuongTrinhDaoTaoService {

    private final ChuongTrinhDaoTaoRepository ctdtRepo;
    private final NganhRepository nganhRepo;

    public ChuongTrinhDaoTaoService(ChuongTrinhDaoTaoRepository ctdtRepo,
            NganhRepository nganhRepo) {
        this.ctdtRepo = ctdtRepo;
        this.nganhRepo = nganhRepo;
    }

    public List<ChuongTrinhDaoTao> getAll() {
        List<ChuongTrinhDaoTao> list = ctdtRepo.findAll();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((c1, c2) -> collator.compare(c1.getTenCTDT(), c2.getTenCTDT()));
        return list;
    }

    public ChuongTrinhDaoTao getById(int id) {
        return ctdtRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Curriculum not found"));
    }

    public void save(ChuongTrinhDaoTao ctdt) {
        ctdtRepo.save(ctdt);
    }

    public void delete(int id) {
        ctdtRepo.deleteById(id);
    }

    public long countDangApDung() {
        return ctdtRepo.countByTrangThai("Hoạt động");
    }

    public long countNgungApDung() {
        return ctdtRepo.countByTrangThai("Tạm dừng");
    }

    public List<Nganh> getAllNganh() {
        return nganhRepo.findAll();
    }
}
