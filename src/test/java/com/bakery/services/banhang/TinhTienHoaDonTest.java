package com.bakery.services.banhang;

import com.bakery.model.dto.banhang.YeuCauChiTietDonHangDTO;
import com.bakery.model.dto.banhang.YeuCauTaoDonHangDTO;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Tính tiền hóa đơn có thuế 8,5%")
class TinhTienHoaDonTest {
    private final ThanhToanService service = new ThanhToanService();

    private YeuCauTaoDonHangDTO gioHang(YeuCauChiTietDonHangDTO... items) {
        YeuCauTaoDonHangDTO request = new YeuCauTaoDonHangDTO();
        request.setItems(List.of(items));
        return request;
    }

    private YeuCauChiTietDonHangDTO dong(int soLuong, double donGia) {
        YeuCauChiTietDonHangDTO item = new YeuCauChiTietDonHangDTO();
        item.setSoLuong(soLuong);
        item.setDonGia(donGia);
        return item;
    }

    @Test
    @DisplayName("Một dòng 100.000 đ thì phải trả 108.500 đ")
    void tinhTienHoaDon_motDong_coThue() {
        assertEquals(108_500, service.tinhTienHoaDon(gioHang(dong(1, 100_000))), 0.01);
    }

    @Test
    @DisplayName("Nhiều dòng thì cộng tiền hàng trước rồi tính thuế")
    void tinhTienHoaDon_nhieuDong_congTruocThueSau() {
        assertEquals(271_250,
                service.tinhTienHoaDon(gioHang(dong(2, 100_000), dong(1, 50_000))), 0.01);
    }

    @Test
    @DisplayName("Yêu cầu null thì trả về 0")
    void tinhTienHoaDon_null_traVe0() {
        assertEquals(0, service.tinhTienHoaDon(null), 0.01);
    }
}
