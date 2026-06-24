package com.example.quanlysinhvien.service;

import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.quanlysinhvien.model.LichSuThaoTac;
import com.example.quanlysinhvien.repository.LichSuThaoTacRepository;

@Service
public class LichSuThaoTacService {

    private final LichSuThaoTacRepository repository;

    public LichSuThaoTacService(LichSuThaoTacRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void ghiLog(String thaoTac, String doiTuong, String chiTiet) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String nguoiThucHien = (auth != null && auth.getName() != null) ? auth.getName() : "SYSTEM";

        LichSuThaoTac log = new LichSuThaoTac();
        log.setNguoiThucHien(nguoiThucHien);
        log.setThaoTac(thaoTac);
        log.setDoiTuong(doiTuong);
        log.setChiTiet(chiTiet);
        log.setThoiGian(LocalDateTime.now());

        repository.save(log);
    }
}
