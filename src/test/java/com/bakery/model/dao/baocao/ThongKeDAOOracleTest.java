package com.bakery.model.dao.baocao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Schema Oracle thử nghiệm đã cài đặt; không commit fixture hoặc ghi thông tin kết nối. */
@EnabledIfEnvironmentVariable(named = "BAKERY_TEST_DB_CONFIG", matches = ".+")
class ThongKeDAOOracleTest {
    @Test
    @DisplayName("Thu ròng ghi nhận cọc và hoàn một phần đúng ngày, kỳ và ca, kể cả chuyển khoản")
    void getDoanhThu_cocVaHoanKhacNgay_dungKyVaCa() throws Exception {
        Properties cauHinh = new Properties();
        try (InputStream tep = Files.newInputStream(Path.of(System.getenv("BAKERY_TEST_DB_CONFIG")))) {
            cauHinh.load(tep);
        }
        try (Connection ketNoi = DriverManager.getConnection(cauHinh.getProperty("db.url"),
                cauHinh.getProperty("db.user"), cauHinh.getProperty("db.password"))) {
            ketNoi.setAutoCommit(false);
            // DAO chỉ mượn connection, test rollback tất cả thay đổi ở finally.
            Connection ketNoiMuon = (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[] { Connection.class }, (proxy, phuongThuc, thamSo) -> {
                        if (phuongThuc.getName().equals("close")) return null;
                        try {
                            return phuongThuc.invoke(ketNoi, thamSo);
                        } catch (InvocationTargetException loi) {
                            throw loi.getCause();
                        }
                    });
            ThongKeDAO dao = new ThongKeDAO() {
                @Override
                protected Connection moKetNoi() {
                    return ketNoiMuon;
                }
            };
            try {
                long maCaThu = them(ketNoi, "INSERT INTO CALAMVIEC (MANV, MAMAYPOS) "
                        + "VALUES ((SELECT MIN(MANV) FROM NHANVIEN), 'COC_TEST')", "MACA");
                long maCaHoan = them(ketNoi, "INSERT INTO CALAMVIEC (MANV, MAMAYPOS) "
                        + "VALUES ((SELECT MIN(MANV) FROM NHANVIEN), 'HOAN_TEST')", "MACA");
                String[] loai = { "DAY", "DAY", "WEEK", "MONTH", "QUARTER", "YEAR", "SHIFT", "SHIFT" };
                String[] giaTri = { "30/06/2090", "01/07/2090", "30/06/2090", "06/2090", "2/2090", "2090",
                        Long.toString(maCaThu), Long.toString(maCaHoan) };
                double[] truoc = new double[loai.length];
                for (int i = 0; i < loai.length; i++) truoc[i] = dao.getDoanhThu(loai[i], giaTri[i]);
                long maDon = them(ketNoi, "INSERT INTO DONDATHANG "
                        + "(NGAYGIONHANBANH, MANV_LAP, MATRANGTHAI, HINHTHUCNHAN, TIENDACOC, TONGTIENHDBAN) "
                        + "VALUES (CURRENT_TIMESTAMP + INTERVAL '1' DAY, "
                        + "(SELECT MIN(MANV) FROM NHANVIEN), "
                        + "(SELECT MIN(MATRANGTHAI) FROM TRANGTHAIDON WHERE TENTRANGTHAI = N'Hủy'), 1, 100000, 500000)", "MADON");
                assertThrows(IllegalStateException.class, () -> dao.getDoanhThu("YEAR", "2090"),
                        "Chặn báo cáo khi chưa đối soát cọc lịch sử");
                String themGiaoDich = "INSERT INTO GIAODICHCOCHOAN (MADON, THOIDIEM, MACA, MAPTTT, MANV, LOAIGD, SOTIEN) "
                        + "SELECT ?, TO_TIMESTAMP(?, 'DD/MM/YYYY'), ?, MAPTTT, "
                        + "(SELECT MIN(MANV) FROM NHANVIEN), ?, ? FROM PHUONGTHUCTT WHERE TENPTTT = ?";
                try (PreparedStatement lenh = ketNoi.prepareStatement(themGiaoDich)) {
                    lenh.setLong(1, maDon);
                    lenh.setString(2, "30/06/2090");
                    lenh.setLong(3, maCaThu);
                    lenh.setString(4, "THU_COC");
                    lenh.setInt(5, 100000);
                    lenh.setNString(6, "Tiền mặt");
                    assertEquals(1, lenh.executeUpdate());
                    lenh.setString(2, "01/07/2090");
                    lenh.setLong(3, maCaHoan);
                    lenh.setString(4, "HOAN_COC");
                    lenh.setInt(5, 40000);
                    lenh.setNString(6, "Chuyển khoản");
                    assertEquals(1, lenh.executeUpdate());
                }
                double[] mongDoi = { 100000, -40000, 60000, 100000, 100000, 60000, 100000, -40000 };
                for (int i = 0; i < loai.length; i++) {
                    assertEquals(mongDoi[i], dao.getDoanhThu(loai[i], giaTri[i]) - truoc[i], 0.001,
                            loai[i] + " " + giaTri[i]);
                }
                assertEquals(100000, dao.getXuHuongDoanhThu("DAY", "30/06/2090").get("0h"), 0.001);
                assertEquals(-40000, dao.getXuHuongDoanhThu("MONTH", "07/2090").get("01/07"), 0.001);
                assertEquals(60000, dao.getXuHuongDoanhThu("WEEK", "30/06/2090")
                        .values().stream().mapToDouble(Double::doubleValue).sum(), 0.001);
                assertEquals(100000, dao.getXuHuongDoanhThu("QUARTER", "2/2090").get("06/2090"), 0.001);
                assertEquals(60000, dao.getDoanhThu12ThangTrongNam(2090)
                        .values().stream().mapToDouble(Double::doubleValue).sum(), 0.001);
                double homNayTruoc = dao.getDoanhThuHomNay();
                double bayNgayTruoc = dao.getDoanhThu7NgayQua().values().stream().mapToDouble(Double::doubleValue).sum();
                double bangTruoc = dao.getThongKeTheoNgay().stream().mapToDouble(dong -> Double.parseDouble(dong[1])).sum();
                try (PreparedStatement lenh = ketNoi.prepareStatement(
                        "UPDATE GIAODICHCOCHOAN SET THOIDIEM = CURRENT_TIMESTAMP WHERE MADON = ? AND LOAIGD = 'THU_COC'")) {
                    lenh.setLong(1, maDon);
                    assertEquals(1, lenh.executeUpdate());
                }
                assertEquals(100000, dao.getDoanhThuHomNay() - homNayTruoc, 0.001);
                assertEquals(100000, dao.getDoanhThu7NgayQua().values().stream().mapToDouble(Double::doubleValue).sum() - bayNgayTruoc, 0.001);
                assertEquals(100000, dao.getThongKeTheoNgay().stream().mapToDouble(dong -> Double.parseDouble(dong[1])).sum() - bangTruoc, 0.001);
            } finally {
                ketNoi.rollback();
            }
        }
    }

    private long them(Connection ketNoi, String sql, String cotKhoa) throws Exception {
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql, new String[] { cotKhoa })) {
            assertEquals(1, lenh.executeUpdate());
            try (ResultSet khoa = lenh.getGeneratedKeys()) {
                khoa.next();
                return khoa.getLong(1);
            }
        }
    }
}
