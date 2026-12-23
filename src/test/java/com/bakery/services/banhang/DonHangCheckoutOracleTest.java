package com.bakery.services.banhang;

import com.bakery.model.dto.banhang.DonDatHangDTO;
import com.bakery.model.dto.banhang.YeuCauChiTietDonHangDTO;
import com.bakery.model.dto.banhang.YeuCauTaoDonHangDTO;
import com.bakery.utils.DBConnect;
import com.bakery.utils.SessionContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.*;

/** Chỉ chạy trên schema thử nghiệm dùng một lần: procedure có COMMIT thật. */
@EnabledIfEnvironmentVariable(named = "BAKERY_CHECKOUT_ORACLE_TEST", matches = "true")
class DonHangCheckoutOracleTest {
    private final QuanLyDonHangService dichVu = new QuanLyDonHangService();
    private Connection ketNoi;
    private int maNV;
    private int maCa;
    private int maSP;
    private int maMe;
    private int maKH;
    private int maTienMat;
    private int maChuyenKhoan;

    @BeforeEach
    void taoDuLieuRieng() throws Exception {
        ketNoi = DBConnect.getConnection();
        assertNotNull(ketNoi);
        maNV = them("INSERT INTO NHANVIEN (HOTEN, SDT) VALUES ('Checkout test', '0900000000')", "MANV");
        maCa = them("INSERT INTO CALAMVIEC (MANV, MAMAYPOS) VALUES (?, 'MERGE_TEST')", "MACA", maNV);
        int maDM = them("INSERT INTO DANHMUCSP (TENDM) VALUES ('Checkout test')", "MADM");
        maSP = them("INSERT INTO SANPHAM (MADM, TENSP, GIABAN, SOLUONGTON, THOIGIANBAOQUAN) "
                + "VALUES (?, 'Checkout test', 27000, 100, 7)", "MASP", maDM);
        int maPX = them("INSERT INTO PHIEUXUATKHO (MANV, LYDOXUAT) VALUES (?, 'Lam banh')", "MAPX", maNV);
        maMe = them("INSERT INTO MESANXUAT (MASP, SOLUONGSANXUAT, MANV, MAPX) VALUES (?, 100, ?, ?)",
                "MAME", maSP, maNV, maPX);
        String soDienThoai = "09" + Long.toString(System.nanoTime()).substring(5);
        maKH = them("INSERT INTO KHACHHANG (HOTEN, SDT) VALUES ('Checkout member', ?)", "MAKH", soDienThoai);
        maTienMat = (int) docSo("SELECT MAPTTT FROM PHUONGTHUCTT WHERE TENPTTT = N'Tiền mặt'");
        maChuyenKhoan = (int) docSo("SELECT MAPTTT FROM PHUONGTHUCTT WHERE TENPTTT = N'Chuyển khoản'");
        SessionContext.createSession(new SessionContext.AuthSession(maNV, 1, "test", "test", "test", Set.of()));
        SessionContext.getInstance().moCa(maCa);
    }

    @AfterEach
    void dongKetNoi() throws Exception {
        SessionContext.clear();
        if (ketNoi != null) ketNoi.close();
    }

    @Test
    void cocTienMatCoThueDuocLuuVaKhongThuLapKhiDaTraDu() throws Exception {
        int maDon = dichVu.taoDonHang(yeuCau(0, 29_295, maTienMat), maCa);
        DonDatHangDTO don = dichVu.layTomTatDonHang(maDon);
        assertEquals(29_295, don.getTienDaCoc().doubleValue());
        assertEquals(0, don.getPhanTramGiamGia());
        assertEquals(29_295, docSo("SELECT SUM(SOTIEN) FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
        assertEquals(29_295, docSo("SELECT SUM(SOTIEN) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        var hoaDon = new ThanhToanService().chotHoaDonDatHang(don);
        assertEquals(0, hoaDon.getTongTienThanhToan().doubleValue());
        assertEquals(1, docSo("SELECT COUNT(*) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        kiemTraTonKho(99);
    }

    @Test
    void giamGiaVaCocChuyenKhoanKhongLamTangTienMat() throws Exception {
        int maDon = dichVu.taoDonHang(yeuCau(.1, 26_366, maChuyenKhoan), maCa);
        DonDatHangDTO don = dichVu.layTomTatDonHang(maDon);
        assertEquals(10, don.getPhanTramGiamGia());
        assertEquals(26_366, don.getTienDaCoc().doubleValue());
        assertEquals(maChuyenKhoan, docSo("SELECT MAPTTT FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
        assertEquals(maCa, docSo("SELECT MACA FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
        assertEquals(0, docSo("SELECT COUNT(*) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        var hoaDon = new ThanhToanService().chotHoaDonDatHang(don);
        assertEquals(0, hoaDon.getTongTienThanhToan().doubleValue());
        assertEquals(0, docSo("SELECT COUNT(*) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        kiemTraTonKho(99);
    }

    @Test
    void giamGiaVaCocMotPhanChiThuDungSoTienConLai() throws Exception {
        int maDon = dichVu.taoDonHang(yeuCau(.1, 13_000, maTienMat), maCa);
        var hoaDon = new ThanhToanService().chotHoaDonDatHang(dichVu.layTomTatDonHang(maDon));
        assertEquals(13_366, hoaDon.getTongTienThanhToan().doubleValue());
        assertEquals(26_366, docSo("SELECT SUM(SOTIEN) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        assertEquals(13_000, docSo("SELECT SUM(SOTIEN) FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
    }

    @Test
    void caKhongHopLeRollbackCaDonCocVaTonKho() throws Exception {
        assertThrows(Exception.class, () -> dichVu.taoDonHang(yeuCau(.1, 13_000, maTienMat), -1));
        kiemTraKhongGhiDon();
    }

    @Test
    void cocVuotTongSauGiamRollbackTatCa() throws Exception {
        assertThrows(Exception.class, () -> dichVu.taoDonHang(yeuCau(.1, 26_367, maTienMat), maCa));
        kiemTraKhongGhiDon();
    }

    @Test
    void khongDuTonKhoKhongGhiDonVaKhongThuCoc() throws Exception {
        var yeuCau = yeuCau(.1, 13_000, maTienMat);
        yeuCau.getItems().getFirst().setSoLuong(101);
        assertThrows(Exception.class, () -> dichVu.taoDonHang(yeuCau, maCa));
        kiemTraKhongGhiDon();
    }

    @Test
    void huyDonGiamGiaHoanDungMeVaCocChiMotLan() throws Exception {
        int maDon = dichVu.taoDonHang(yeuCau(.1, 13_000, maTienMat), maCa);
        dichVu.huyDonVaHoanCoc(maDon, "Kiểm thử ghép nhánh", maNV, "Đã cọc", 13_000, maCa, maTienMat);
        kiemTraTonKho(100);
        assertEquals(2, docSo("SELECT COUNT(*) FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
        assertThrows(Exception.class, () -> dichVu.huyDonVaHoanCoc(
                maDon, "Không hoàn lần hai", maNV, "Đã cọc", 13_000, maCa, maTienMat));
        kiemTraTonKho(100);
        assertEquals(2, docSo("SELECT COUNT(*) FROM GIAODICHCOCHOAN WHERE MADON = ?", maDon));
    }

    @Test
    void banLeGiamGiaTuChoiThieuTienVaChapNhanDuTien() throws Exception {
        var yeuCau = yeuCau(.1, 0, maTienMat);
        var thanhToan = new ThanhToanService();
        assertThrows(IllegalArgumentException.class, () -> thanhToan.thanhToanTrucTiep(yeuCau, 26_000));
        kiemTraKhongGhiDon();
        var hoaDon = thanhToan.thanhToanTrucTiep(yeuCau, 26_366);
        assertEquals(26_366, hoaDon.getTongTienThanhToan().doubleValue());
        assertEquals(26_366, docSo("SELECT SUM(SOTIEN) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        kiemTraTonKho(99);
    }

    private YeuCauTaoDonHangDTO yeuCau(double tyLeGiam, double tienCoc, int maPTTT) {
        var yeuCau = new YeuCauTaoDonHangDTO();
        yeuCau.setMaNVLap(maNV);
        yeuCau.setMaKH(maKH);
        yeuCau.setHinhThucNhan(2);
        yeuCau.setNgayGioNhanBanh(LocalDateTime.now().plusDays(2));
        yeuCau.setDiaChiGiao("Địa chỉ kiểm thử");
        yeuCau.setPhanTramGiamGia(tyLeGiam);
        yeuCau.setTienDaCoc(tienCoc);
        yeuCau.setMaPTTT(maPTTT);
        yeuCau.setItems(List.of(new YeuCauChiTietDonHangDTO(maSP, 1, 27_000, false, "", "")));
        return yeuCau;
    }

    private void kiemTraKhongGhiDon() throws Exception {
        assertEquals(0, docSo("SELECT COUNT(*) FROM DONDATHANG WHERE MANV_LAP = ?", maNV));
        assertEquals(0, docSo("SELECT COUNT(*) FROM PHIEUTHUCHI WHERE MACA = ?", maCa));
        assertEquals(0, docSo("SELECT COUNT(*) FROM GIAODICHCOCHOAN WHERE MACA = ?", maCa));
        kiemTraTonKho(100);
    }

    private void kiemTraTonKho(int soLuong) throws Exception {
        assertEquals(soLuong, docSo("SELECT SOLUONGTON FROM SANPHAM WHERE MASP = ?", maSP));
        assertEquals(soLuong, docSo("SELECT SOLUONGCONLAI FROM MESANXUAT WHERE MAME = ?", maMe));
    }

    private double docSo(String sql, Object... thamSo) throws Exception {
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) lenh.setObject(i + 1, thamSo[i]);
            try (ResultSet ketQua = lenh.executeQuery()) {
                assertTrue(ketQua.next());
                return ketQua.getDouble(1);
            }
        }
    }

    private int them(String sql, String cotMa, Object... thamSo) throws Exception {
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql, new String[] { cotMa })) {
            for (int i = 0; i < thamSo.length; i++) lenh.setObject(i + 1, thamSo[i]);
            assertEquals(1, lenh.executeUpdate());
            try (ResultSet ketQua = lenh.getGeneratedKeys()) {
                assertTrue(ketQua.next());
                return ketQua.getInt(1);
            }
        }
    }
}
