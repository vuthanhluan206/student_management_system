package com.example.quanlysinhvien.service;

import com.example.quanlysinhvien.model.HocPhan;
import com.example.quanlysinhvien.model.LopHocPhan;
import com.example.quanlysinhvien.repository.HocPhanRepository;
import com.example.quanlysinhvien.repository.LopHocPhanRepository;
import com.example.quanlysinhvien.repository.NganhRepository;
import com.example.quanlysinhvien.repository.NhanvienRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@SuppressWarnings("null")
public class HocPhanService {

    @Autowired
    private HocPhanRepository hocPhanRepository;

    @Autowired
    private LopHocPhanRepository lopHocPhanRepository;

    @Autowired
    private NhanvienRepository nhanvienRepository;

    @Autowired
    private NganhRepository nganhRepository;

    // ===================== FIND ALL =====================
    public List<HocPhan> findAll() {
        List<HocPhan> list = hocPhanRepository.findAllWithNganh();
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((h1, h2) -> collator.compare(h1.getTenHocPhan(), h2.getTenHocPhan()));
        return list;
    }

    // ===================== SEARCH =====================
    public List<HocPhan> search(String keyword) {
        List<HocPhan> list;
        if (keyword == null || keyword.trim().isEmpty()) {
            list = hocPhanRepository.findAllWithNganh();
        } else {
            list = hocPhanRepository.searchByKeyword(keyword.trim());
        }
        java.text.Collator collator = java.text.Collator.getInstance(java.util.Locale.of("vi", "VN"));
        list.sort((h1, h2) -> collator.compare(h1.getTenHocPhan(), h2.getTenHocPhan()));
        return list;
    }

    // ===================== FIND BY ID =====================
    public Optional<HocPhan> findById(Integer id) {
        return hocPhanRepository.findById(id);
    }

    // ===================== SAVE =====================
    @Transactional
    public void save(HocPhan hocPhan, List<LopHocPhan> listLopHP,
            List<Integer> giangVienIds, Integer nganhId) {

        // Assign major directly (Many-to-One)
        if (nganhId != null) {
            nganhRepository.findById(nganhId).ifPresent(hocPhan::setNganh);
        }

        HocPhan saved = hocPhanRepository.save(hocPhan);

        // Save each course class
        if (listLopHP != null) {
            for (int i = 0; i < listLopHP.size(); i++) {
                LopHocPhan lop = listLopHP.get(i);

                // Skip class with empty or null class code
                if (lop.getMaLopHP() == null || lop.getMaLopHP().trim().isEmpty())
                    continue;

                // Check duplicate code in DB - throw exception instead of skipping
                if (lopHocPhanRepository.existsByMaLopHP(lop.getMaLopHP())) {
                    throw new RuntimeException(
                            "Class code '" + lop.getMaLopHP() + "' already exists in the system!");
                }

                lop.setHocPhan(saved);

                // Assign lecturer
                if (giangVienIds != null && i < giangVienIds.size()
                        && giangVienIds.get(i) != null) {
                    nhanvienRepository.findById(giangVienIds.get(i))
                            .ifPresent(lop::setGiangVien);
                }

                lopHocPhanRepository.save(lop);
            }
        }
    }

    // ===================== UPDATE =====================
    @Transactional
    public void update(HocPhan hocPhan, List<LopHocPhan> listLopHP,
            List<Integer> giangVienIds, Integer nganhId) {

        HocPhan existing = hocPhanRepository.findById(hocPhan.getId())
                .orElseThrow(() -> new RuntimeException("Course not found!"));

        // 1. Update basic course info
        existing.setMaHocPhan(hocPhan.getMaHocPhan());
        existing.setTenHocPhan(hocPhan.getTenHocPhan());
        existing.setSoTinChi(hocPhan.getSoTinChi());
        existing.setSoTietLyThuyet(hocPhan.getSoTietLyThuyet());
        existing.setSoTietThucHanh(hocPhan.getSoTietThucHanh());
        existing.setHocPhi(hocPhan.getHocPhi());

        if (nganhId != null) {
            nganhRepository.findById(nganhId).ifPresent(existing::setNganh);
        } else {
            existing.setNganh(null);
        }

        hocPhanRepository.save(existing);

        // 2. Get old class list to handle deletion
        List<LopHocPhan> lopCuTrongDB = lopHocPhanRepository.findByHocPhanId(existing.getId());
        Set<Integer> idGiuLai = new HashSet<>();

        if (listLopHP != null) {
            int giangVienIndex = 0; // separate index, avoiding shift when skipping

            for (LopHocPhan lop : listLopHP) {
                if (lop.getMaLopHP() == null || lop.getMaLopHP().trim().isEmpty())
                    continue;

                lop.setHocPhan(existing);

                // 3. Assign lecturer
                if (giangVienIds != null && giangVienIndex < giangVienIds.size()
                        && giangVienIds.get(giangVienIndex) != null) {
                    nhanvienRepository.findById(giangVienIds.get(giangVienIndex))
                            .ifPresent(lop::setGiangVien);
                }
                giangVienIndex++;

                // 4. Automatically generate schedule time if class session is provided and time is empty
                if (lop.getCaHoc() != null &&
                        (lop.getGioHoc() == null || lop.getGioHoc().trim().isEmpty())) {
                    lop.setGioHoc(mapCaHocToGio(lop.getCaHoc()));
                }

                Integer lopId = lop.getId();

                if (lopId == null) {
                    // New class - check duplicate code
                    if (lopHocPhanRepository.existsByMaLopHP(lop.getMaLopHP())) {
                        throw new RuntimeException(
                                "Class code '" + lop.getMaLopHP() + "' already exists!");
                    }
                } else {
                    // Existing class - check duplicate code only if modified
                    lopHocPhanRepository.findById(lopId).ifPresent(lopCu -> {
                        if (!lopCu.getMaLopHP().equals(lop.getMaLopHP())
                                && lopHocPhanRepository.existsByMaLopHP(lop.getMaLopHP())) {
                            throw new RuntimeException(
                                    "Class code '" + lop.getMaLopHP() + "' already exists!");
                        }
                    });
                    idGiuLai.add(lopId); // Mark to keep
                }

                lopHocPhanRepository.save(lop);
            }
        }

        // Delete old classes not kept in the form
        for (LopHocPhan lopCu : lopCuTrongDB) {
            if (!idGiuLai.contains(lopCu.getId())) {
                lopHocPhanRepository.delete(lopCu);
            }
        }
    }

    // 5. Delete old classes not in the form
    @Transactional
    public void deleteById(Integer id) {
        hocPhanRepository.deleteById(id);
    }

    public long countHocPhan() {
        return hocPhanRepository.count();
    }

    // Helper to automatically generate class time from session
    private String mapCaHocToGio(Integer caHoc) {
        return switch (caHoc) {
            case 1 -> "07:00 - 09:25";
            case 2 -> "09:35 - 12:00";
            case 3 -> "13:00 - 15:25";
            case 4 -> "15:35 - 18:00";
            default -> "";
        };
    }
}