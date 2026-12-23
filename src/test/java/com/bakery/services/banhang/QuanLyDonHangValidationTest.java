package com.bakery.services.banhang;

import com.bakery.model.dto.banhang.YeuCauTaoDonHangDTO;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuanLyDonHangValidationTest {
    @Test
    void thieuDanhSachMonBaoLoiNghiepVuTruocKhiGoiDao() {
        var yeuCau = new YeuCauTaoDonHangDTO();
        yeuCau.setMaNVLap(1);
        yeuCau.setHinhThucNhan(1);
        yeuCau.setNgayGioNhanBanh(LocalDateTime.now());
        var dichVu = new QuanLyDonHangService();
        yeuCau.setItems(null);
        var loi = assertThrows(IllegalArgumentException.class, () -> dichVu.taoDonHang(yeuCau));
        assertTrue(loi.getMessage().contains("ít nhất 1 sản phẩm"));
        yeuCau.setItems(List.of());
        assertThrows(IllegalArgumentException.class, () -> dichVu.taoDonHang(yeuCau));
    }
}
