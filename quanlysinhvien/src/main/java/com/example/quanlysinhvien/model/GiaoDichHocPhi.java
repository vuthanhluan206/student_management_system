package com.example.quanlysinhvien.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "giao_dich_hoc_phi")
public class GiaoDichHocPhi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "sinh_vien_id", nullable = false)
    private SinhVien sinhVien;

    private Double soTienNop;

    private LocalDateTime ngayGiaoDich;

    @Column(unique = true, nullable = false)
    private String maGiaoDich;

    private String phuongThuc; // 'VIETQR', 'TIEN_MAT', 'CHUYEN_KHOAN'

    private String trangThai;  // 'THANH_CONG', 'CHO_DUYET', 'THAT_BAI'

    private String noiDungCK;

    public GiaoDichHocPhi() {
    }

    public GiaoDichHocPhi(SinhVien sinhVien, Double soTienNop, LocalDateTime ngayGiaoDich, String maGiaoDich, String phuongThuc, String trangThai, String noiDungCK) {
        this.sinhVien = sinhVien;
        this.soTienNop = soTienNop;
        this.ngayGiaoDich = ngayGiaoDich;
        this.maGiaoDich = maGiaoDich;
        this.phuongThuc = phuongThuc;
        this.trangThai = trangThai;
        this.noiDungCK = noiDungCK;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public SinhVien getSinhVien() {
        return sinhVien;
    }

    public void setSinhVien(SinhVien sinhVien) {
        this.sinhVien = sinhVien;
    }

    public Double getSoTienNop() {
        return soTienNop;
    }

    public void setSoTienNop(Double soTienNop) {
        this.soTienNop = soTienNop;
    }

    public LocalDateTime getNgayGiaoDich() {
        return ngayGiaoDich;
    }

    public void setNgayGiaoDich(LocalDateTime ngayGiaoDich) {
        this.ngayGiaoDich = ngayGiaoDich;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getNoiDungCK() {
        return noiDungCK;
    }

    public void setNoiDungCK(String noiDungCK) {
        this.noiDungCK = noiDungCK;
    }
}
