package com.bakery.model.dto;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Thời hạn của token và mã OTP")
class AccountTokenDTOTest {
    private AccountTokenDTO token(LocalDateTime hetHan) {
        return new AccountTokenDTO(1, "OTP_123456", hetHan);
    }

    @Test
    @DisplayName("Còn hạn 10 phút thì còn hiệu lực")
    void conHieuLuc_chuaDenHan_dung() {
        assertTrue(token(LocalDateTime.now().plusMinutes(10)).conHieuLuc());
    }

    @Test
    @DisplayName("Quá hạn 1 phút thì hết hiệu lực")
    void conHieuLuc_quaHan_sai() {
        assertFalse(token(LocalDateTime.now().minusMinutes(1)).conHieuLuc());
    }
}
