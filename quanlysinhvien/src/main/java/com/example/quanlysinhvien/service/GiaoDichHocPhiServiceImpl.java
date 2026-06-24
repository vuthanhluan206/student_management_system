package com.example.quanlysinhvien.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.quanlysinhvien.model.GiaoDichHocPhi;
import com.example.quanlysinhvien.model.HocPhan;
import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.GiaoDichHocPhiRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@Service
public class GiaoDichHocPhiServiceImpl implements GiaoDichHocPhiService {

    private final GiaoDichHocPhiRepository giaoDichHocPhiRepository;
    private final SinhVienRepository sinhVienRepository;
    private final LichSuThaoTacService auditLogService;

    public GiaoDichHocPhiServiceImpl(GiaoDichHocPhiRepository giaoDichHocPhiRepository,
                                     SinhVienRepository sinhVienRepository,
                                     LichSuThaoTacService auditLogService) {
        this.giaoDichHocPhiRepository = giaoDichHocPhiRepository;
        this.sinhVienRepository = sinhVienRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    public List<GiaoDichHocPhi> getHistoryForStudent(int sinhVienId) {
        return giaoDichHocPhiRepository.findBySinhVienId(sinhVienId);
    }

    @Override
    public double getTongHocPhiCuaSinhVien(int sinhVienId) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new RuntimeException("Student ID not found: " + sinhVienId));
        
        double totalTuition = 0.0;
        if (sv.getDanhSachKetQuaHocTap() != null) {
            for (KetQuaHocTap kq : sv.getDanhSachKetQuaHocTap()) {
                if (kq.getLopHocPhan() != null && kq.getLopHocPhan().getHocPhan() != null) {
                    HocPhan hp = kq.getLopHocPhan().getHocPhan();
                    int donGia = (hp.getHocPhi() != null) ? hp.getHocPhi() : 450000;
                    int soTC = (hp.getSoTinChi() != null) ? hp.getSoTinChi() : 0;
                    totalTuition += (double) donGia * soTC;
                }
            }
        }
        return totalTuition;
    }

    @Override
    public double getHocPhiDaDongCuaSinhVien(int sinhVienId) {
        List<GiaoDichHocPhi> successfulTx = giaoDichHocPhiRepository.findBySinhVienId(sinhVienId);
        double totalPaid = 0.0;
        for (GiaoDichHocPhi tx : successfulTx) {
            if ("THANH_CONG".equalsIgnoreCase(tx.getTrangThai())) {
                totalPaid += tx.getSoTienNop();
            }
        }
        return totalPaid;
    }

    @Override
    public double getHocPhiConNoCuaSinhVien(int sinhVienId) {
        double tong = getTongHocPhiCuaSinhVien(sinhVienId);
        double daDong = getHocPhiDaDongCuaSinhVien(sinhVienId);
        double no = tong - daDong;
        return no > 0 ? no : 0.0;
    }

    @Override
    @Transactional
    public GiaoDichHocPhi taoYeuCauThanhToan(int sinhVienId, double soTien, String phuongThuc, String noiDung) {
        SinhVien sv = sinhVienRepository.findById(sinhVienId)
                .orElseThrow(() -> new RuntimeException("Student ID not found: " + sinhVienId));
        
        String maTx = "HP" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        GiaoDichHocPhi tx = new GiaoDichHocPhi(
                sv,
                soTien,
                LocalDateTime.now(),
                maTx,
                phuongThuc,
                "CHO_DUYET", // Default is pending approval / payment check
                noiDung
        );
        auditLogService.ghiLog("Tạo yêu cầu thanh toán", "GiaoDichHocPhi", "Created tuition payment request for student: " + sv.getMaSV() + ", Tx Code: " + maTx + ", Amount: " + soTien);
        return giaoDichHocPhiRepository.save(tx);
    }

    @Override
    @Transactional
    public void xacNhanThanhToan(String maGiaoDich, String trangThai) {
        GiaoDichHocPhi tx = giaoDichHocPhiRepository.findByMaGiaoDich(maGiaoDich)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + maGiaoDich));
        tx.setTrangThai(trangThai);
        auditLogService.ghiLog("Xác nhận thanh toán", "GiaoDichHocPhi", "Confirmed payment for transaction: " + maGiaoDich + ", New status: " + trangThai + ", Student: " + tx.getSinhVien().getMaSV());
        giaoDichHocPhiRepository.save(tx);
    }

    @Override
    public List<GiaoDichHocPhi> getAllTransactions() {
        return giaoDichHocPhiRepository.findAll();
    }
}
