package com.example.quanlysinhvien.service;

import java.util.List;
import com.example.quanlysinhvien.model.ThongBao;

public interface ThongBaoService {
    List<ThongBao> getNotificationsForStudent(int sinhVienId);
    
    long getUnreadCount(int sinhVienId);
    
    void markAsRead(int notificationId);
    
    void createNotification(String tieuDe, String noiDung, String loaiThongBao, Integer sinhVienId);
}
