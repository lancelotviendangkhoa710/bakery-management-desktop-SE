package com.bakery.model.dao.banhang;

import com.bakery.model.dto.banhang.DonDatHangDTO;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DonHangDAOBindingTest {
    @Test
    void taoDonHang_truyenDocLapPhuongThucCaVaGiamGia() throws Exception {
        Map<Integer, Object> thamSo = new HashMap<>();
        CallableStatement lenh = (CallableStatement) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] { CallableStatement.class },
                (doiTuong, phuongThuc, giaTri) -> {
                    switch (phuongThuc.getName()) {
                        case "setInt", "setString", "setTimestamp", "setBigDecimal", "setDouble" ->
                            thamSo.put((Integer) giaTri[0], giaTri[1]);
                        case "setNull" -> thamSo.put((Integer) giaTri[0], null);
                        case "registerOutParameter" -> {
                            assertEquals(9, giaTri[0]);
                            assertEquals(Types.NUMERIC, giaTri[1]);
                        }
                        case "execute" -> { return false; }
                        case "getInt" -> { return 42; }
                    }
                    return null;
                });
        Connection ketNoi = (Connection) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { Connection.class }, (doiTuong, phuongThuc, giaTri) -> {
                    if (phuongThuc.getName().equals("prepareCall")) {
                        assertEquals(12, ((String) giaTri[0]).chars().filter(kyTu -> kyTu == '?').count());
                        return lenh;
                    }
                    return null;
                });
        DonHangDAO dao = new DonHangDAO() {
            @Override
            protected Connection moKetNoi() { return ketNoi; }
        };
        DonDatHangDTO don = new DonDatHangDTO();
        don.setNgayGioNhanBanh(LocalDateTime.now().plusDays(2));
        don.setTienDaCoc(BigDecimal.valueOf(50_000));
        don.setPhanTramGiamGia(10);

        assertEquals(42, dao.taoDonHang(don, List.of(), List.of(), 2, 17));
        assertEquals(2, thamSo.get(10));
        assertEquals(17, thamSo.get(11));
        assertEquals(10.0, thamSo.get(12));
        assertEquals(BigDecimal.valueOf(50_000), thamSo.get(5));

        assertEquals(42, dao.taoDonHang(don, List.of(), List.of()));
        assertNull(thamSo.get(10));
        assertNull(thamSo.get(11));
        assertEquals(10.0, thamSo.get(12));
    }
}
