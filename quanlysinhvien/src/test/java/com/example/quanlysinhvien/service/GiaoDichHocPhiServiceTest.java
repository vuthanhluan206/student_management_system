package com.example.quanlysinhvien.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.quanlysinhvien.model.GiaoDichHocPhi;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.GiaoDichHocPhiRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
public class GiaoDichHocPhiServiceTest {

    @Mock
    private GiaoDichHocPhiRepository repository;

    @Mock
    private SinhVienRepository sinhVienRepository;

    @Mock
    private LichSuThaoTacService auditLogService;

    @InjectMocks
    private GiaoDichHocPhiServiceImpl service;

    private SinhVien mockSinhVien;
    private GiaoDichHocPhi mockGiaoDich;

    @BeforeEach
    void setUp() {
        mockSinhVien = new SinhVien();
        mockSinhVien.setId(1);
        mockSinhVien.setMaSV("SV001");

        mockGiaoDich = new GiaoDichHocPhi();
        mockGiaoDich.setSinhVien(mockSinhVien);
        mockGiaoDich.setSoTienNop(500000.0);
        mockGiaoDich.setMaGiaoDich("TX12345");
        mockGiaoDich.setTrangThai("CHO_DUYET");
    }

    @Test
    void testTaoYeuCauThanhToan() {
        when(sinhVienRepository.findById(1)).thenReturn(Optional.of(mockSinhVien));
        when(repository.save(any(GiaoDichHocPhi.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GiaoDichHocPhi tx = service.taoYeuCauThanhToan(1, 500000.0, "VIETQR", "Nộp học phí");

        assertNotNull(tx);
        assertEquals(500000.0, tx.getSoTienNop());
        assertEquals("CHO_DUYET", tx.getTrangThai());
        assertEquals(mockSinhVien, tx.getSinhVien());

        verify(auditLogService, times(1)).ghiLog(eq("Tạo yêu cầu thanh toán"), eq("GiaoDichHocPhi"), anyString());
        verify(repository, times(1)).save(any(GiaoDichHocPhi.class));
    }

    @Test
    void testXacNhanThanhToan() {
        when(repository.findByMaGiaoDich("TX12345")).thenReturn(Optional.of(mockGiaoDich));
        when(repository.save(any(GiaoDichHocPhi.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.xacNhanThanhToan("TX12345", "THANH_CONG");

        assertEquals("THANH_CONG", mockGiaoDich.getTrangThai());
        verify(auditLogService, times(1)).ghiLog(eq("Xác nhận thanh toán"), eq("GiaoDichHocPhi"), anyString());
        verify(repository, times(1)).save(mockGiaoDich);
    }
}
