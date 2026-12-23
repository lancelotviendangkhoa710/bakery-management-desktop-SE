package com.bakery.services.kho;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Quy tắc công thức")
class CongThucServiceTest {
    private final CongThucService service = new CongThucService();

    @Test
    @DisplayName("Định mức bằng 0 thì không được lưu")
    void luuCongThuc_dinhMucBang0_biChan() {
        Exception loi = assertThrows(Exception.class, () -> service.luuCongThuc(1, 1, 0));
        assertEquals("Định mức phải lớn hơn 0.", loi.getMessage());
    }
}
