package com.example.quanlysinhvien.dto;

public class KhoaGPADTO {
    private String tenKhoa;
    private Double gpaTrungBinh;

    public KhoaGPADTO(String tenKhoa, Double gpaTrungBinh) {
        this.tenKhoa = tenKhoa;
        if (gpaTrungBinh != null) {
            this.gpaTrungBinh = Math.round(gpaTrungBinh * 100.0) / 100.0;
        } else {
            this.gpaTrungBinh = 0.0;
        }
    }

    public String getTenKhoa() {
        return tenKhoa;
    }

    public void setTenKhoa(String tenKhoa) {
        this.tenKhoa = tenKhoa;
    }

    public Double getGpaTrungBinh() {
        return gpaTrungBinh;
    }

    public void setGpaTrungBinh(Double gpaTrungBinh) {
        this.gpaTrungBinh = gpaTrungBinh;
    }
}
