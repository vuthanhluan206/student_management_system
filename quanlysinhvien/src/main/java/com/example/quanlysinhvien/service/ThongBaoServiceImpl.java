package com.example.quanlysinhvien.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.model.ThongBao;
import com.example.quanlysinhvien.repository.SinhVienRepository;
import com.example.quanlysinhvien.repository.ThongBaoRepository;

@Service
public class ThongBaoServiceImpl implements ThongBaoService {

    private final ThongBaoRepository thongBaoRepository;
    private final SinhVienRepository sinhVienRepository;

    public ThongBaoServiceImpl(ThongBaoRepository thongBaoRepository, SinhVienRepository sinhVienRepository) {
        this.thongBaoRepository = thongBaoRepository;
        this.sinhVienRepository = sinhVienRepository;
    }

    @Override
    public List<ThongBao> getNotificationsForStudent(int sinhVienId) {
        return thongBaoRepository.findBySinhVienOrBroadcast(sinhVienId);
    }

    @Override
    public long getUnreadCount(int sinhVienId) {
        return thongBaoRepository.countUnreadNotifications(sinhVienId);
    }

    @Override
    @Transactional
    public void markAsRead(int notificationId) {
        thongBaoRepository.findById(notificationId).ifPresent(t -> {
            t.setDaDoc(true);
            thongBaoRepository.save(t);
        });
    }

    @Override
    @Transactional
    public void createNotification(String tieuDe, String noiDung, String loaiThongBao, Integer sinhVienId) {
        SinhVien sv = null;
        if (sinhVienId != null) {
            sv = sinhVienRepository.findById(sinhVienId).orElse(null);
        }
        
        ThongBao tb = new ThongBao(
                tieuDe,
                noiDung,
                LocalDateTime.now(),
                loaiThongBao,
                sv,
                false
        );
        thongBaoRepository.save(tb);
    }
}
