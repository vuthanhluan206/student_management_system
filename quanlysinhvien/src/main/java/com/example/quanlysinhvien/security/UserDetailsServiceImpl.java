package com.example.quanlysinhvien.security;

import com.example.quanlysinhvien.model.Nhanvien;
import com.example.quanlysinhvien.model.SinhVien;
import com.example.quanlysinhvien.repository.NhanvienRepository;
import com.example.quanlysinhvien.repository.SinhVienRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

        private final SinhVienRepository sinhVienRepository;
        private final NhanvienRepository nhanvienRepository;

        public UserDetailsServiceImpl(SinhVienRepository sinhVienRepository,
                        NhanvienRepository nhanvienRepository) {
                this.sinhVienRepository = sinhVienRepository;
                this.nhanvienRepository = nhanvienRepository;
        }

        @Override
        public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
                String localPart = email.toLowerCase().split("@")[0];
                Optional<Nhanvien> nvOpt = nhanvienRepository.findByEmail(email);
                // Check if the staff member is found in the database
                if (nvOpt.isPresent()) {
                        Nhanvien nv = nvOpt.get();

                        // Assign roles to staff:
                        // If role/position is "Quản trị viên" / "Admin" or email contains "admin" -> ROLE_ADMIN
                        // Otherwise -> ROLE_GIANGVIEN
                        String role = "ROLE_GIANGVIEN";
                        if ("Quản trị viên".equalsIgnoreCase(nv.getChucVu())
                                        || "Admin".equalsIgnoreCase(nv.getChucVu())
                                        || localPart.contains("admin")) {
                                role = "ROLE_ADMIN";
                        }
                        return new User(nv.getEmail(), nv.getPassword(),
                                        Collections.singletonList(new SimpleGrantedAuthority(role)));
                }

                Optional<SinhVien> svOpt = sinhVienRepository.findByEmail(email);
                if (svOpt.isPresent()) {
                        SinhVien sv = svOpt.get();
                        return new User(sv.getEmail(), sv.getPassword(),
                                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_SINHVIEN")));
                }

                throw new UsernameNotFoundException("Account not found with email: " + email);
        }
}
