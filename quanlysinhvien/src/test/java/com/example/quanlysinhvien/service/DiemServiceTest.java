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

import com.example.quanlysinhvien.model.HocPhan;
import com.example.quanlysinhvien.model.KetQuaHocTap;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.KetQuaRepository;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
public class DiemServiceTest {

    @Mock
    private KetQuaRepository ketQuaRepository;

    @Mock
    private LichSuThaoTacService auditLogService;

    @InjectMocks
    private DiemService diemService;

    private KetQuaHocTap mockKetQua;
    private SinhVien mockSinhVien;
    private LopHocPhan mockLopHocPhan;

    @BeforeEach
    void setUp() {
        mockSinhVien = new SinhVien();
        mockSinhVien.setId(1);
        mockSinhVien.setMaSV("SV001");

        mockLopHocPhan = new LopHocPhan();
        mockLopHocPhan.setId(101);
        mockLopHocPhan.setHocPhan(new HocPhan());

        mockKetQua = new KetQuaHocTap();
        mockKetQua.setId(500);
        mockKetQua.setSinhVien(mockSinhVien);
        mockKetQua.setLopHocPhan(mockLopHocPhan);
    }

    @Test
    void testCapNhatDiem_DuDiem() {
        when(ketQuaRepository.findById(500)).thenReturn(Optional.of(mockKetQua));
        when(ketQuaRepository.save(any(KetQuaHocTap.class))).thenAnswer(invocation -> invocation.getArgument(0));

        KetQuaHocTap result = diemService.capNhatDiem(500, 10.0f, 9.0f, 8.0f);

        assertNotNull(result);
        assertEquals(10.0f, result.getDiemChuyenCan());
        assertEquals(9.0f, result.getDiemGiuaKy());
        assertEquals(8.0f, result.getDiemCuoiKy());
        // Điểm tổng kết = 10*0.1 + 9*0.3 + 8*0.6 = 1.0 + 2.7 + 4.8 = 8.5
        assertEquals(8.5f, result.getDiemTongKet());
        assertEquals("A", result.getDiemChu());
        assertTrue(result.getTrangThaiQuaMon());

        verify(auditLogService, times(1)).ghiLog(eq("Cập nhật điểm"), eq("Diem"), anyString());
        verify(ketQuaRepository, times(1)).save(mockKetQua);
    }

    @Test
    void testCapNhatDiem_ThieuDiem() {
        when(ketQuaRepository.findById(500)).thenReturn(Optional.of(mockKetQua));
        when(ketQuaRepository.save(any(KetQuaHocTap.class))).thenAnswer(invocation -> invocation.getArgument(0));

        KetQuaHocTap result = diemService.capNhatDiem(500, 10.0f, null, 8.0f);

        assertNotNull(result);
        assertNull(result.getDiemTongKet());
        assertNull(result.getDiemChu());
        assertNull(result.getTrangThaiQuaMon());

        verify(ketQuaRepository, times(1)).save(mockKetQua);
    }
}
