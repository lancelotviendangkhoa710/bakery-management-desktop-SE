package com.bakery.services.banhang;

import com.bakery.model.dto.banhang.YeuCauChiTietDonHangDTO;
import com.bakery.model.dto.banhang.YeuCauTaoDonHangDTO;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Quy tắc đơn hàng")
class QuanLyDonHangServiceTest {
    private final QuanLyDonHangService service = new QuanLyDonHangService();

    @Test
    @DisplayName("Đơn đã hoàn thành thì không được chuyển sang Hủy")
    void chuyenTrangThai_donHoanThanh_biChan() {
        assertThrows(IllegalStateException.class,
                () -> service.chuyenTrangThaiDon(1, 2, 1, 1, "Hoàn thành", "Hủy"));
    }

    @Test
    @DisplayName("Trạng thái mới không được trùng trạng thái hiện tại")
    void chuyenTrangThai_trungTrangThai_biChan() {
        assertThrows(IllegalArgumentException.class,
                () -> service.chuyenTrangThaiDon(1, 2, 1, 1, "Đang làm", "Đang làm"));
    }

    @Test
    @DisplayName("Bánh tùy chỉnh không được hẹn nhận lúc 8:00 hôm sau")
    void taoDonHang_banhTuyChinhNhanSom_biChan() {
        YeuCauChiTietDonHangDTO banh = new YeuCauChiTietDonHangDTO();
        banh.setCustom(true);

        YeuCauTaoDonHangDTO yeuCau = new YeuCauTaoDonHangDTO();
        yeuCau.setMaNVLap(1);
        yeuCau.setHinhThucNhan(1);
        yeuCau.setNgayGioNhanBanh(LocalDate.now().plusDays(1).atTime(8, 0));
        yeuCau.setItems(List.of(banh));

        IllegalArgumentException loi = assertThrows(IllegalArgumentException.class,
                () -> service.taoDonHang(yeuCau));
        assertTrue(loi.getMessage().contains("9:00"));
    }
}
