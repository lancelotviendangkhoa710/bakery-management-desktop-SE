package com.bakery.services.hethong;

import com.bakery.model.dao.hethong.CauHinhGioiHanDAO;
import com.bakery.model.dto.hethong.CauHinhGioiHanDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CauHinhGioiHanServiceTest {

    private static final LocalDate NGAY_NHAN = LocalDate.of(2026, 12, 25);

    /** Chỉ ngày sản xuất (ngày nhận trừ 1) có cấu hình; không cần CSDL. */
    private static CauHinhGioiHanService service(int gioiHan, int daNhan) {
        return new CauHinhGioiHanService(new CauHinhGioiHanDAO() {
            @Override
            public CauHinhGioiHanDTO layTheoNgay(LocalDate ngay) {
                if (!ngay.equals(NGAY_NHAN.minusDays(1))) return null;
                CauHinhGioiHanDTO dto = new CauHinhGioiHanDTO();
                dto.setGioiHanSoBanh(gioiHan);
                dto.setSoBanhDaNhan(daNhan);
                return dto;
            }
        });
    }

    @Test
    void conSuatThiNhanDon() {
        assertDoesNotThrow(() -> service(2, 0).kiemTraNangLuc(NGAY_NHAN, 2));
    }

    @Test
    void ngaySanXuatDaDayThiTuChoi() {
        assertThrows(Exception.class, () -> service(2, 2).kiemTraNangLuc(NGAY_NHAN, 1));
    }

    @Test
    void datVuotSoSuatConLaiThiTuChoi() {
        assertThrows(Exception.class, () -> service(2, 1).kiemTraNangLuc(NGAY_NHAN, 2));
    }

    @Test
    void ngayChuaCauHinhDungGioiHanMacDinh() {
        CauHinhGioiHanService s = service(2, 2);
        LocalDate ngayKhac = NGAY_NHAN.plusDays(5);
        assertDoesNotThrow(() -> s.kiemTraNangLuc(ngayKhac, 50));
        assertThrows(Exception.class, () -> s.kiemTraNangLuc(ngayKhac, 51));
    }
}
