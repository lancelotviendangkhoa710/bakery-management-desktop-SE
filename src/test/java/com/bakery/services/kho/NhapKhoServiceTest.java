package com.bakery.services.kho;

import com.bakery.model.dto.kho.CTPhieuNhapDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Kiểm tra dữ liệu nhập kho")
class NhapKhoServiceTest {
    private final NhapKhoService service = new NhapKhoService();

    private CTPhieuNhapDTO dong(double soLuong, LocalDate hanSuDung) {
        CTPhieuNhapDTO dto = new CTPhieuNhapDTO();
        dto.setMaNL(1);
        dto.setSoLuong(soLuong);
        dto.setDonGia(BigDecimal.valueOf(10_000));
        dto.setHanSuDung(hanSuDung);
        return dto;
    }

    @Test
    @DisplayName("Số lượng 0 thì báo một lỗi")
    void validate_soLuongBang0_motLoi() {
        assertEquals(1, service.validate(List.of(dong(0, LocalDate.now().plusDays(30)))).size());
    }

    @Test
    @DisplayName("Lô đã hết hạn hôm qua thì báo một lỗi")
    void validate_hetHan_motLoi() {
        assertEquals(1, service.validate(List.of(dong(5, LocalDate.now().minusDays(1)))).size());
    }
}
