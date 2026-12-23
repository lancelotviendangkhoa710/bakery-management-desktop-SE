package com.bakery.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("integration")
@DisplayName("Truy vấn thật trên Oracle")
public class DbQueryTest {
    private Connection moKetNoi() {
        try {
            return DBConnect.getConnection();
        } catch (Exception e) {
            return null;
        }
    }

    @Test
    @DisplayName("Đọc được nguyên liệu mã 2 kèm đơn vị tính")
    void testQueryNguyenLieu() throws Exception {
        try (Connection conn = moKetNoi()) {
            assumeTrue(conn != null, "Bỏ qua vì không kết nối được Oracle");
            String sql = "SELECT nl.TENNL, dvt.TENDVT FROM NGUYENLIEU nl "
                    + "JOIN DONVITINH dvt ON nl.MADVT = dvt.MADVT WHERE nl.MANL = 2";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Không tìm thấy nguyên liệu MANL = 2");
                assertNotNull(rs.getString("TENNL"));
            }
        }
    }
}
