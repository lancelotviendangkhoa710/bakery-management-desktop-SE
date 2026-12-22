package com.bakery.model.dao.baocao;

import com.bakery.model.dao.BaseDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThongKeDAO extends BaseDAO {

    private static final String NGUON_THU_RONG = "(SELECT NGAYXUATHD, MACA, TONGTIENTHANHTOAN FROM HOADON "
            + "WHERE NVL(UPPER(TRANGTHAI), 'ACTIVE') <> 'CANCELLED' UNION ALL "
            + "SELECT THOIDIEM AS NGAYXUATHD, MACA, "
            + "CASE WHEN LOAIGD = 'THU_COC' THEN SOTIEN ELSE -SOTIEN END AS TONGTIENTHANHTOAN "
            + "FROM GIAODICHCOCHOAN)";

    private void kiemTraDoiSoatCoc(Connection conn) throws Exception {
        try (PreparedStatement kiemTra = conn.prepareStatement(
                "SELECT COUNT(*) FROM DONDATHANG D WHERE NVL(D.TIENDACOC, 0) > 0 "
                + "AND NOT EXISTS (SELECT 1 FROM GIAODICHCOCHOAN G "
                + "WHERE G.MADON = D.MADON AND G.LOAIGD = 'THU_COC')");
                ResultSet chuaDoiSoat = kiemTra.executeQuery()) {
            chuaDoiSoat.next();
            int soDon = chuaDoiSoat.getInt(1);
            if (soDon > 0) {
                throw new IllegalStateException("Còn " + soDon
                        + " đơn cọc lịch sử chưa đối soát. Cần bổ sung sổ thu/hoàn từ chứng từ "
                        + "trước khi xem báo cáo thu ròng; xem docs/deposit-reconciliation.md.");
            }
        }
    }

    /**
     * Mở connection với Isolation Level = SERIALIZABLE cho báo cáo.
     * Đảm bảo snapshot nhất quán — dù session khác INSERT/UPDATE/COMMIT,
     * tất cả query trong cùng connection này vẫn thấy dữ liệu như lúc mở.
     * PHẢI gọi conn.commit() hoặc conn.rollback() sau khi dùng xong để giải phóng
     * snapshot.
     */
    private Connection moKetNoiBaoCao() throws Exception {
        Connection conn = moKetNoi();
        conn.setAutoCommit(false);
        conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
        return conn;
    }

    public double getDoanhThuHomNay() throws Exception {
        String sql = "SELECT NVL(SUM(TONGTIENTHANHTOAN), 0) FROM " + NGUON_THU_RONG + " WHERE TRUNC(NGAYXUATHD) = TRUNC(SYSDATE)";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            kiemTraDoiSoatCoc(conn);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            handleException("getDoanhThuHomNay", e);
        }
        return 0;
    }

    public double getDoanhThuHomQua() throws Exception {
        String sql = "SELECT NVL(SUM(TONGTIENTHANHTOAN), 0) FROM " + NGUON_THU_RONG + " WHERE TRUNC(NGAYXUATHD) = TRUNC(SYSDATE - 1)";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            kiemTraDoiSoatCoc(conn);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            handleException("getDoanhThuHomQua", e);
        }
        return 0;
    }

    public int getTongSoDonHomNay() throws Exception {
        String sql = "SELECT COUNT(*) FROM HOADON WHERE NVL(TRANGTHAI, 'active') <> 'cancelled' AND TRUNC(NGAYXUATHD) = TRUNC(SYSDATE)";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            handleException("getTongSoDonHomNay", e);
        }
        return 0;
    }

    public Map<String, Double> getDoanhThu7NgayQua() throws Exception {
        Map<String, Double> result = new LinkedHashMap<>();
        // Query groups by date for the last 7 days.
        String sql = "SELECT TO_CHAR(NGAYXUATHD, 'DD/MM') AS NGAY, SUM(TONGTIENTHANHTOAN) " +
                "FROM " + NGUON_THU_RONG + " " +
                "WHERE NGAYXUATHD >= TRUNC(SYSDATE) - 6 AND NGAYXUATHD < TRUNC(SYSDATE) + 1 " +
                "GROUP BY TO_CHAR(NGAYXUATHD, 'DD/MM'), TRUNC(NGAYXUATHD) " +
                "ORDER BY TRUNC(NGAYXUATHD) ASC";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            kiemTraDoiSoatCoc(conn);
            while (rs.next()) {
                result.put(rs.getString(1), rs.getDouble(2));
            }
        } catch (SQLException e) {
            handleException("getDoanhThu7NgayQua", e);
        }
        return result;
    }

    public Map<String, Integer> getTop5BanChay() throws Exception {
        Map<String, Integer> result = new LinkedHashMap<>();
        // Chỉ tính đơn HOÀN THÀNH — filter qua TRANGTHAIDON để tránh đếm đơn Hủy
        String sql = "SELECT S.TENSP, SUM(C.SOLUONG) AS TONG " +
                "FROM CTDONHANG C " +
                "JOIN SANPHAM S ON C.MASP = S.MASP " +
                "JOIN DONDATHANG D ON C.MADON = D.MADON " +
                "JOIN TRANGTHAIDON TT ON TT.MATRANGTHAI = D.MATRANGTHAI " +
                "WHERE UPPER(TT.TENTRANGTHAI) = UPPER(N'Hoàn thành') " +
                "GROUP BY S.MASP, S.TENSP " +
                "ORDER BY TONG DESC " +
                "FETCH FIRST 5 ROWS ONLY";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            handleException("getTop5BanChay", e);
        }
        return result;
    }

    public List<String[]> getGiaoDichMoiNhat() throws Exception {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT H.MAHD, NVL(K.HOTEN, 'Khách lẻ'), H.TONGTIENTHANHTOAN, H.LOAIHD " +
                "FROM HOADON H " +
                "LEFT JOIN DONDATHANG D ON H.MADON = D.MADON " +
                "LEFT JOIN KHACHHANG K ON D.MAKH = K.MAKH " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' " +
                "ORDER BY H.NGAYXUATHD DESC " +
                "FETCH FIRST 10 ROWS ONLY";
        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String maHd = "#HD-" + rs.getInt(1);
                String tenKh = rs.getString(2);
                String mon = "Chi tiết hóa đơn"; // Hard to aggregate correctly in one simple query without LISTAGG
                String tongTien = String.format("%,.0fđ", rs.getDouble(3));
                String trangThai = "Đã hoàn thành";
                result.add(new String[] { maHd, tenKh, mon, tongTien, trangThai });
            }
        } catch (SQLException e) {
            handleException("getGiaoDichMoiNhat", e);
        }
        return result;
    }

    public double getDoanhThu(String loai, String giaTri) throws Exception {
        String condition = "";
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(NGAYXUATHD, 'YYYY') = ?";
                break;
            case "SHIFT":
                condition = "MACA = ?";
                break;
            default:
                return getDoanhThuHomNay();
        }

        // Thu ròng theo thời điểm giao dịch: hóa đơn chỉ thu phần còn lại sau cọc.
        // Không suy đoán lịch sử thu/hoàn từ tổng cọc hoặc ghi chú phiếu thu chi.
        String sql = "SELECT NVL(SUM(TONGTIENTHANHTOAN), 0) FROM " + NGUON_THU_RONG + " WHERE " + condition;

        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            kiemTraDoiSoatCoc(conn);
            pstmt.setString(1, giaTri);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next())
                    return rs.getDouble(1);
            }
        } catch (SQLException e) {
            handleException("getDoanhThu", e);
        }
        return 0;
    }

    public Map<String, Double> getXuHuongDoanhThu(String loai, String giaTri) throws Exception {
        Map<String, Double> result = new LinkedHashMap<>();

        if ("DAY".equals(loai)) {
            // Xu hướng theo giờ trong ngày (0h–23h)
            for (int h = 0; h < 24; h++)
                result.put(h + "h", 0.0);
            String sql = "SELECT TO_NUMBER(TO_CHAR(NGAYXUATHD, 'HH24')) AS GIO, " +
                    "NVL(SUM(TONGTIENTHANHTOAN), 0) AS DOANH_THU " +
                    "FROM " + NGUON_THU_RONG + " " +
                    "WHERE TRUNC(NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY') " +
                    "GROUP BY TO_NUMBER(TO_CHAR(NGAYXUATHD, 'HH24')) ORDER BY GIO";
            try (Connection conn = moKetNoi(); PreparedStatement ps = conn.prepareStatement(sql)) {
                kiemTraDoiSoatCoc(conn);
                ps.setString(1, giaTri);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next())
                        result.put(rs.getInt(1) + "h", rs.getDouble(2));
                }
            } catch (SQLException e) {
                handleException("getXuHuongDoanhThu[DAY]", e);
            }
            return result;

        } else if ("WEEK".equals(loai)) {
            // Xu hướng theo thứ (Thứ 2 → CN); giaTri = Thứ Hai "dd/MM/yyyy"
            String[] thuNames = { "Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "CN" };
            for (String thu : thuNames)
                result.put(thu, 0.0);
            String sql = "SELECT TRUNC(NGAYXUATHD) AS NGAY, NVL(SUM(TONGTIENTHANHTOAN), 0) AS DOANH_THU " +
                    "FROM " + NGUON_THU_RONG + " " +
                    "WHERE (TRUNC(NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6 " +
                    "GROUP BY TRUNC(NGAYXUATHD) ORDER BY TRUNC(NGAYXUATHD)";
            try (Connection conn = moKetNoi(); PreparedStatement ps = conn.prepareStatement(sql)) {
                kiemTraDoiSoatCoc(conn);
                ps.setString(1, giaTri);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.sql.Date sqlDate = rs.getDate("NGAY");
                        if (sqlDate != null) {
                            java.time.DayOfWeek dow = sqlDate.toLocalDate().getDayOfWeek();
                            result.put(thuNames[dow.getValue() - 1], rs.getDouble("DOANH_THU"));
                        }
                    }
                }
            } catch (SQLException e) {
                handleException("getXuHuongDoanhThu[WEEK]", e);
            }
            return result;
        }

        String sql = "";
        if ("MONTH".equals(loai)) {
            sql = "SELECT TO_CHAR(NGAYXUATHD, 'DD/MM') AS NGAY, SUM(TONGTIENTHANHTOAN) " +
                    "FROM " + NGUON_THU_RONG + " WHERE TO_CHAR(NGAYXUATHD, 'MM/YYYY') = ? " +
                    "GROUP BY TO_CHAR(NGAYXUATHD, 'DD/MM'), TRUNC(NGAYXUATHD) ORDER BY TRUNC(NGAYXUATHD)";
        } else if ("QUARTER".equals(loai)) {
            sql = "SELECT TO_CHAR(NGAYXUATHD, 'MM/YYYY') AS THANG, SUM(TONGTIENTHANHTOAN) " +
                    "FROM " + NGUON_THU_RONG + " WHERE TO_CHAR(NGAYXUATHD, 'Q/YYYY') = ? " +
                    "GROUP BY TO_CHAR(NGAYXUATHD, 'MM/YYYY'), TO_CHAR(NGAYXUATHD, 'MM') ORDER BY TO_CHAR(NGAYXUATHD, 'MM')";
        } else if ("YEAR".equals(loai)) {
            sql = "SELECT TO_CHAR(NGAYXUATHD, 'MM/YYYY') AS THANG, SUM(TONGTIENTHANHTOAN) " +
                    "FROM " + NGUON_THU_RONG + " WHERE TO_CHAR(NGAYXUATHD, 'YYYY') = ? " +
                    "GROUP BY TO_CHAR(NGAYXUATHD, 'MM/YYYY'), TO_CHAR(NGAYXUATHD, 'MM') ORDER BY TO_CHAR(NGAYXUATHD, 'MM')";
        } else {
            return getDoanhThu7NgayQua();
        }
        try (Connection conn = moKetNoi(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            kiemTraDoiSoatCoc(conn);
            pstmt.setString(1, giaTri);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next())
                    result.put(rs.getString(1), rs.getDouble(2));
            }
        } catch (SQLException e) {
            handleException("getXuHuongDoanhThu", e);
        }
        return result;
    }

    public List<String[]> getChiTietGiaoDich(String loai, String giaTri) throws Exception {
        List<String[]> result = new ArrayList<>();
        String condition = "";
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(H.NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(H.NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(H.NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(H.NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(H.NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                return getGiaoDichMoiNhat();
        }

        String sql = "SELECT H.MAHD, NVL(K.HOTEN, 'Khách lẻ'), H.TONGTIENTHANHTOAN, H.LOAIHD " +
                "FROM HOADON H " +
                "LEFT JOIN DONDATHANG D ON H.MADON = D.MADON " +
                "LEFT JOIN KHACHHANG K ON D.MAKH = K.MAKH " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND " + condition + " ORDER BY H.NGAYXUATHD DESC";

        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, giaTri);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new String[] { "#HD-" + rs.getInt(1), rs.getString(2), "Hóa đơn " + rs.getString(4),
                            String.format("%,.0fđ", rs.getDouble(3)), "Hoàn thành" });
                }
            }
        } catch (SQLException e) {
            handleException("getChiTietGiaoDich", e);
        }
        return result;
    }

    public List<String[]> getBaoCaoTonKho(java.time.LocalDate tuNgay, java.time.LocalDate denNgay)
            throws Exception {
        List<String[]> result = new ArrayList<>();

        // Tồn đầu kỳ = nhập trước tuNgay - xuất trước tuNgay
        // Nhập kỳ = tổng nhập trong [tuNgay, denNgay]
        // Xuất kỳ = tổng xuất trong [tuNgay, denNgay] (Lam banh + Huy)
        // Tồn cuối = đầu kỳ + nhập kỳ - xuất kỳ
        String sql = "SELECT NL.TENNL, DVT.TENDVT, " +
                "  NVL(SUM(CASE WHEN CTN.NGAYNHAP  < TO_DATE(?, 'DD/MM/YYYY') THEN CTN.SOLUONG  ELSE 0 END), 0) " +
                "  - NVL(SUM(CASE WHEN CX.NGAYXUAT < TO_DATE(?, 'DD/MM/YYYY') THEN CX.SOLUONG   ELSE 0 END), 0) AS TON_DAU, "
                +
                "  NVL(SUM(CASE WHEN CTN.NGAYNHAP BETWEEN TO_DATE(?, 'DD/MM/YYYY') AND TO_DATE(?, 'DD/MM/YYYY') THEN CTN.SOLUONG ELSE 0 END), 0) AS NHAP_KY, "
                +
                "  NVL(SUM(CASE WHEN CX.NGAYXUAT  BETWEEN TO_DATE(?, 'DD/MM/YYYY') AND TO_DATE(?, 'DD/MM/YYYY') THEN CX.SOLUONG  ELSE 0 END), 0) AS XUAT_KY "
                +
                "FROM NGUYENLIEU NL " +
                "LEFT JOIN DONVITINH DVT ON DVT.MADVT = NL.MADVT " +
                "LEFT JOIN (" +
                // FIX Bug2: MAPN (không phải MAPNK) — confirmed từ PhieuNhapKhoDAO
                "  SELECT CTN2.MANL, CTN2.SOLUONG, TRUNC(PNK.NGAYNHAP) AS NGAYNHAP " +
                "  FROM CTPHIEUNHAP CTN2 " +
                "  JOIN PHIEUNHAPKHO PNK ON PNK.MAPN = CTN2.MAPN" +
                ") CTN ON CTN.MANL = NL.MANL " +
                "LEFT JOIN (" +
                // FIX Bug3: CTPHIEUXUAT_NL không có MANL — phải join CTPHIEUNHAP qua MALO
                "  SELECT CTN3.MANL, CX2.SOLUONG, TRUNC(PX.NGAYXUAT) AS NGAYXUAT " +
                "  FROM CTPHIEUXUAT_NL CX2 " +
                "  JOIN CTPHIEUNHAP    CTN3 ON CTN3.MALO = CX2.MALO " +
                "  JOIN PHIEUXUATKHO   PX   ON PX.MAPX   = CX2.MAPX" +
                ") CX ON CX.MANL = NL.MANL " +
                "WHERE NL.THOIDIEMXOA IS NULL " +
                // FIX Bug1: MANNL → MANL
                "GROUP BY NL.MANL, NL.TENNL, DVT.TENDVT " +
                "HAVING NVL(SUM(CTN.SOLUONG), 0) > 0 OR NVL(SUM(CX.SOLUONG), 0) > 0 " +
                "ORDER BY NL.TENNL";

        String tu = tuNgay != null ? tuNgay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "01/01/1900";
        String den = denNgay != null ? denNgay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        try (Connection conn = moKetNoiBaoCao();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tu); // ton dau - ngaynhap <
            ps.setString(2, tu); // ton dau - ngayxuat <
            ps.setString(3, tu); // nhap ky from
            ps.setString(4, den); // nhap ky to
            ps.setString(5, tu); // xuat ky from
            ps.setString(6, den); // xuat ky to
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double tonDau = rs.getDouble("TON_DAU");
                    double nhapKy = rs.getDouble("NHAP_KY");
                    double xuatKy = rs.getDouble("XUAT_KY");
                    double tonCuoi = tonDau + nhapKy - xuatKy;
                    result.add(new String[] {
                            rs.getString("TENNL"),
                            rs.getString("TENDVT") != null ? rs.getString("TENDVT") : "",
                            String.format("%.2f", tonDau),
                            String.format("%.2f", nhapKy),
                            String.format("%.2f", xuatKy),
                            String.format("%.2f", tonCuoi)
                    });
                }
            }
            conn.commit(); // Giải phóng snapshot SERIALIZABLE
        } catch (SQLException e) {
            handleException("getBaoCaoTonKho", e);
        }
        return result;
    }

    /**
     * Tính giá vốn hàng bán (COGS) trong kỳ.
     *
     * FIX Task 1.1: Dùng CT.DONGIAVON (snapshot tại thời điểm bán) thay vì
     * SP.GIAVON (giá hiện tại).
     * SP.GIAVON thay đổi theo thời gian → báo cáo kỳ cũ sẽ sai khi giá vốn NL thay
     * đổi.
     * CT.DONGIAVON được freeze bởi trigger TRG_ASSIGN_PRICE tại thời điểm tạo đơn.
     */
    public double getGiaVon(String loai, String giaTri) throws Exception {
        String condition;
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(H.NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(H.NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(H.NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(H.NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(H.NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                condition = "TRUNC(H.NGAYXUATHD) = TRUNC(SYSDATE)";
                break;
        }

        // COGS = SUM(số lượng × giá vốn snapshot tại thời điểm bán)
        // Dùng CT.DONGIAVON — không JOIN SANPHAM để tránh đọc giá hiện tại
        String sql = "SELECT NVL(SUM(CT.SOLUONG * NVL(CT.DONGIAVON, 0)), 0) AS GIA_VON " +
                "FROM HOADON H " +
                "JOIN CTDONHANG CT ON CT.MADON = H.MADON " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND " + condition;

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!condition.contains("SYSDATE"))
                ps.setString(1, giaTri);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getDouble("GIA_VON");
            }
        } catch (SQLException e) {
            handleException("getGiaVon", e);
        }
        return 0;
    }

    /**
     * UC52 / UC43 — Thống kê tồn kho nguyên liệu theo trạng thái.
     * Trả Map: "HET_HANG" | "SAP_HET" | "DU_HANG" → số lượng loại nguyên liệu.
     */
    public Map<String, Long> getTonKhoTongHop() throws Exception {
        Map<String, Long> result = new LinkedHashMap<>();
        result.put("HET_HANG", 0L);
        result.put("SAP_HET", 0L);
        result.put("DU_HANG", 0L);

        String sql = "SELECT " +
                "  SUM(CASE WHEN SOLUONGTONTONG <= 0                             THEN 1 ELSE 0 END) AS HET_HANG, " +
                "  SUM(CASE WHEN SOLUONGTONTONG > 0 AND SOLUONGTONTONG < MUCTONANTOAN THEN 1 ELSE 0 END) AS SAP_HET, " +
                "  SUM(CASE WHEN SOLUONGTONTONG >= MUCTONANTOAN                 THEN 1 ELSE 0 END) AS DU_HANG " +
                "FROM NGUYENLIEU " +
                "WHERE THOIDIEMXOA IS NULL";

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                result.put("HET_HANG", rs.getLong("HET_HANG"));
                result.put("SAP_HET", rs.getLong("SAP_HET"));
                result.put("DU_HANG", rs.getLong("DU_HANG"));
            }
        } catch (SQLException e) {
            handleException("getTonKhoTongHop", e);
        }
        return result;
    }

    /**
     * UC43 — Lấy danh sách nguyên liệu đang dưới mức tồn an toàn.
     * Trả List: {tenNL, tonKho, mucAnToan, dvt}
     */
    public List<String[]> getNguyenLieuSapHet() throws Exception {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT NL.TENNL, NL.SOLUONGTONTONG, NL.MUCTONANTOAN, DVT.TENDVT " +
                "FROM NGUYENLIEU NL " +
                "LEFT JOIN DONVITINH DVT ON DVT.MADVT = NL.MADVT " +
                "WHERE NL.THOIDIEMXOA IS NULL AND NL.SOLUONGTONTONG < NL.MUCTONANTOAN " +
                "ORDER BY (NL.SOLUONGTONTONG / NULLIF(NL.MUCTONANTOAN, 0)) ASC " +
                "FETCH FIRST 10 ROWS ONLY";

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new String[] {
                        rs.getString("TENNL"),
                        String.format("%.2f", rs.getDouble("SOLUONGTONTONG")),
                        String.format("%.2f", rs.getDouble("MUCTONANTOAN")),
                        rs.getString("TENDVT") != null ? rs.getString("TENDVT") : ""
                });
            }
        } catch (SQLException e) {
            handleException("getNguyenLieuSapHet", e);
        }
        return result;
    }

    public Map<String, Double> getDoanhThuTheoDanhMuc(String loai, String giaTri) throws Exception {
        Map<String, Double> result = new LinkedHashMap<>();
        String condition = "";
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(H.NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(H.NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(H.NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(H.NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(H.NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                condition = "TRUNC(H.NGAYXUATHD) = TRUNC(SYSDATE)";
                break;
        }

        String sql = "SELECT DM.TENDM, NVL(SUM(C.SOLUONG * C.DONGIA), 0) " +
                "FROM HOADON H " +
                "JOIN DONDATHANG D ON H.MADON = D.MADON " +
                "JOIN CTDONHANG C ON D.MADON = C.MADON " +
                "JOIN SANPHAM SP ON C.MASP = SP.MASP " +
                "JOIN DANHMUCSP DM ON SP.MADM = DM.MADM " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND " + condition + " " +
                "GROUP BY DM.TENDM";

        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (!condition.contains("SYSDATE")) {
                pstmt.setString(1, giaTri);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString(1), rs.getDouble(2));
                }
            }
        } catch (SQLException e) {
            handleException("getDoanhThuTheoDanhMuc", e);
        }
        return result;
    }

    /**
     * Dashboard — Thống kê 7 ngày gần nhất: doanh thu, số đơn hoàn thành, số đơn
     * hủy.
     * Trả List String[5]: {ngay_dd_mm, doanhThu, donHoanThanh, donHuy, tongDon}
     */
    public List<String[]> getThongKeTheoNgay() throws Exception {
        List<String[]> result = new ArrayList<>();
        String sql = "WITH NGAY AS (SELECT TRUNC(SYSDATE) - LEVEL + 1 AS MOC FROM DUAL CONNECT BY LEVEL <= 7), "
                + "THU AS (SELECT TRUNC(NGAYXUATHD) AS MOC, SUM(TONGTIENTHANHTOAN) AS TIEN FROM "
                + NGUON_THU_RONG + " GROUP BY TRUNC(NGAYXUATHD)), "
                + "DON AS (SELECT TRUNC(D.NGAYLAP) AS MOC, COUNT(*) AS TONG, "
                + "SUM(CASE WHEN UPPER(TT.TENTRANGTHAI) = UPPER(N'Hoàn thành') THEN 1 ELSE 0 END) AS XONG, "
                + "SUM(CASE WHEN UPPER(TT.TENTRANGTHAI) IN (N'HỦY', 'HUY', N'ĐÃ HỦY', 'DA HUY') "
                + "THEN 1 ELSE 0 END) AS HUY FROM DONDATHANG D JOIN TRANGTHAIDON TT "
                + "ON TT.MATRANGTHAI = D.MATRANGTHAI GROUP BY TRUNC(D.NGAYLAP)) "
                + "SELECT TO_CHAR(NGAY.MOC, 'DD/MM') AS NGAY, NVL(THU.TIEN, 0) AS DOANH_THU, "
                + "NVL(DON.XONG, 0) AS DON_HOAN_THANH, NVL(DON.HUY, 0) AS DON_HUY, NVL(DON.TONG, 0) AS TONG_DON "
                + "FROM NGAY LEFT JOIN THU ON THU.MOC = NGAY.MOC LEFT JOIN DON ON DON.MOC = NGAY.MOC "
                + "ORDER BY NGAY.MOC";

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            kiemTraDoiSoatCoc(conn);
            while (rs.next()) {
                result.add(new String[] {
                        rs.getString("NGAY"),
                        String.format("%.0f", rs.getDouble("DOANH_THU")),
                        String.valueOf(rs.getInt("DON_HOAN_THANH")),
                        String.valueOf(rs.getInt("DON_HUY")),
                        String.valueOf(rs.getInt("TONG_DON"))
                });
            }
        } catch (SQLException e) {
            handleException("getThongKeTheoNgay", e);
        }
        return result;
    }

    /**
     * Đếm tổng số đơn hàng (hóa đơn) trong kỳ.
     */
    public int getTongDon(String loai, String giaTri) throws Exception {
        String condition;
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                condition = "TRUNC(NGAYXUATHD) = TRUNC(SYSDATE)";
                break;
        }
        String sql = "SELECT COUNT(*) FROM HOADON WHERE NVL(TRANGTHAI, 'active') <> 'cancelled' AND " + condition;
        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!condition.contains("SYSDATE"))
                ps.setString(1, giaTri);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            handleException("getTongDon", e);
        }
        return 0;
    }

    /**
     * Đếm số khách hàng tích điểm (có giao dịch qua đơn hàng liên kết) trong kỳ.
     */
    public int getKhachTichDiem(String loai, String giaTri) throws Exception {
        String condition;
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(H.NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(H.NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(H.NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(H.NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(H.NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                condition = "TRUNC(H.NGAYXUATHD) = TRUNC(SYSDATE)";
                break;
        }
        String sql = "SELECT COUNT(DISTINCT D.MAKH) " +
                "FROM HOADON H " +
                "JOIN DONDATHANG D ON D.MADON = H.MADON " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND D.MAKH IS NOT NULL AND " + condition;
        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!condition.contains("SYSDATE"))
                ps.setString(1, giaTri);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            handleException("getKhachTichDiem", e);
        }
        return 0;
    }

    // ── Tích hợp DB Functions có giá trị ─────────────────────────────────────

    /**
     * Gọi FUNC_LOINHUANGOP(P_MAHD) — tính lợi nhuận gộp của một hóa đơn.
     * Lợi nhuận = SUM((DONGIA − DONGIAVON) × SOLUONG) trên tất cả dòng đơn.
     *
     * @param maHD mã hóa đơn cần tính
     * @return lợi nhuận gộp (VND), 0 nếu lỗi hoặc không tìm thấy
     */
    public double getLoiNhuanHoaDon(int maHD) throws Exception {
        String sql = "{ ? = call FUNC_LOINHUANGOP(?) }";
        try (Connection conn = moKetNoi();
                java.sql.CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, java.sql.Types.NUMERIC);
            cs.setInt(2, maHD);
            cs.execute();
            double result = cs.getDouble(1);
            return cs.wasNull() ? 0.0 : result;
        } catch (SQLException e) {
            handleException("getLoiNhuanHoaDon", e);
        }
        return 0.0;
    }

    /**
     * Biểu đồ lợi nhuận theo tháng — Lợi nhuận 12 tháng trong một năm cụ thể.
     * Lợi nhuận = Doanh thu − Giá vốn (COGS từ CT.DONGIAVON snapshot tại thời bán).
     * Trả LinkedHashMap giữ thứ tự Tháng 1 → 12; fill 0 cho tháng chưa có dữ liệu.
     *
     * @param nam năm cần thống kê (VD: 2025)
     * @return Map: "Th.1" … "Th.12" → lợi nhuận (VND)
     */
    public Map<String, Double> getLoiNhuan12ThangTrongNam(int nam) throws Exception {
        Map<String, Double> result = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            result.put("Th." + i, 0.0);
        }

        String sql = "SELECT TO_NUMBER(TO_CHAR(H.NGAYXUATHD, 'MM')) AS THANG, " +
                "       NVL(SUM(H.TONGTIENTHANHTOAN), 0) - " +
                "       NVL(SUM(CT.SOLUONG * NVL(CT.DONGIAVON, 0)), 0) AS LOI_NHUAN " +
                "FROM HOADON H " +
                "JOIN CTDONHANG CT ON CT.MADON = H.MADON " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND TO_CHAR(H.NGAYXUATHD, 'YYYY') = ? " +
                "GROUP BY TO_NUMBER(TO_CHAR(H.NGAYXUATHD, 'MM')) " +
                "ORDER BY THANG";

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(nam));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int thang = rs.getInt("THANG");
                    double loiNhuan = rs.getDouble("LOI_NHUAN");
                    result.put("Th." + thang, loiNhuan);
                }
            }
        } catch (SQLException e) {
            handleException("getLoiNhuan12ThangTrongNam", e);
        }
        return result;
    }

    /**
     * Task 2.4: Gọi FUNC_DOANHTHUTHEOPTTT(tuNgay, denNgay) thay vì inline SQL trùng
     * lặp.
     * Function trả SYS_REFCURSOR — dùng CallableStatement với OracleTypes.CURSOR.
     *
     * @param tuNgay  ngày bắt đầu
     * @param denNgay ngày kết thúc
     */
    public java.util.Map<String, Double> getDoanhThuTheoPTTT(
            java.time.LocalDate tuNgay, java.time.LocalDate denNgay) throws Exception {
        java.util.Map<String, Double> result = new java.util.LinkedHashMap<>();
        java.time.LocalDate tu = tuNgay != null ? tuNgay : java.time.LocalDate.now().withDayOfMonth(1);
        java.time.LocalDate den = denNgay != null ? denNgay : java.time.LocalDate.now();
        String sql = "BEGIN ? := FUNC_DOANHTHUTHEOPTTT(?, ?); END;";
        try (Connection conn = moKetNoi();
                java.sql.CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, oracle.jdbc.OracleTypes.CURSOR);
            cs.setDate(2, java.sql.Date.valueOf(tu));
            cs.setDate(3, java.sql.Date.valueOf(den));
            cs.execute();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs != null && rs.next()) {
                    result.put(rs.getString("TENPTTT"), rs.getDouble("TONGDOANHTHU"));
                }
            }
        } catch (SQLException e) {
            handleException("getDoanhThuTheoPTTT", e);
        }
        return result;
    }

    /**
     * Biểu đồ theo tháng — Doanh thu 12 tháng trong một năm cụ thể.
     * Trả LinkedHashMap giữ thứ tự Tháng 1 → 12; fill 0 cho tháng chưa có dữ liệu.
     *
     * @param nam năm cần thống kê (VD: 2025)
     * @return Map: "Th.1" … "Th.12" → doanh thu (VND)
     */
    public Map<String, Double> getDoanhThu12ThangTrongNam(int nam) throws Exception {
        Map<String, Double> result = new LinkedHashMap<>();
        // Khởi tạo đủ 12 tháng, giá trị 0 để giữ thứ tự trục X ngay cả khi không có dữ
        // liệu
        for (int i = 1; i <= 12; i++) {
            result.put("Th." + i, 0.0);
        }

        String sql = "SELECT TO_NUMBER(TO_CHAR(NGAYXUATHD, 'MM')) AS THANG, " +
                "       NVL(SUM(TONGTIENTHANHTOAN), 0) AS DOANH_THU " +
                "FROM " + NGUON_THU_RONG + " " +
                "WHERE TO_CHAR(NGAYXUATHD, 'YYYY') = ? " +
                "GROUP BY TO_NUMBER(TO_CHAR(NGAYXUATHD, 'MM')) " +
                "ORDER BY THANG";

        try (Connection conn = moKetNoi();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            kiemTraDoiSoatCoc(conn);
            ps.setString(1, String.valueOf(nam));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int thang = rs.getInt("THANG");
                    double doanhThu = rs.getDouble("DOANH_THU");
                    result.put("Th." + thang, doanhThu);
                }
            }
        } catch (SQLException e) {
            handleException("getDoanhThu12ThangTrongNam", e);
        }
        return result;
    }

    /**
     * Gọi FUNC_TOPSANPHAMBANCHAY(tuNgay, denNgay) — Top 5 SP bán chạy theo kỳ tùy
     * chọn.
     * FIX Task 1.2: Thay inline SQL sai tên bảng (DONHANG không tồn tại) bằng
     * FUNC_TOPSANPHAMBANCHAY — function đã filter đúng trạng thái HOÀN THÀNH.
     *
     * @param tuNgay  ngày bắt đầu
     * @param denNgay ngày kết thúc
     * @return Map: tenSP → tổng số lượng bán
     */
    public java.util.Map<String, Integer> getTop5BanChayTheoKy(
            java.time.LocalDate tuNgay, java.time.LocalDate denNgay) throws Exception {
        java.util.Map<String, Integer> result = new java.util.LinkedHashMap<>();
        java.time.LocalDate tu = tuNgay != null ? tuNgay : java.time.LocalDate.now().withDayOfMonth(1);
        java.time.LocalDate den = denNgay != null ? denNgay : java.time.LocalDate.now();
        String sql = "BEGIN ? := FUNC_TOPSANPHAMBANCHAY(?, ?); END;";
        try (Connection conn = moKetNoi();
                java.sql.CallableStatement cs = conn.prepareCall(sql)) {
            cs.registerOutParameter(1, oracle.jdbc.OracleTypes.CURSOR);
            cs.setDate(2, java.sql.Date.valueOf(tu));
            cs.setDate(3, java.sql.Date.valueOf(den));
            cs.execute();
            try (ResultSet rs = (ResultSet) cs.getObject(1)) {
                while (rs != null && rs.next()) {
                    result.put(rs.getString("TENSP"), rs.getInt("TONGSOLUONGBAN"));
                }
            }
        } catch (SQLException e) {
            handleException("getTop5BanChayTheoKy", e);
        }
        return result;
    }

    /**
     * Lấy danh sách doanh thu, giá vốn, lợi nhuận gộp theo từng sản phẩm trong kỳ.
     * Kết hợp cả CTDONHANG (đơn thường) và CTDONTUYCHINH (đơn tùy chỉnh) trong kỳ
     * chỉ định.
     */
    public List<String[]> getLoiNhuanSanPham(String loai, String giaTri) throws Exception {
        List<String[]> result = new ArrayList<>();
        String condition = "";
        switch (loai.toUpperCase()) {
            case "DAY":
                condition = "TRUNC(H.NGAYXUATHD) = TO_DATE(?, 'DD/MM/YYYY')";
                break;
            case "WEEK":
                condition = "(TRUNC(H.NGAYXUATHD) - TO_DATE(?, 'DD/MM/YYYY')) BETWEEN 0 AND 6";
                break;
            case "MONTH":
                condition = "TO_CHAR(H.NGAYXUATHD, 'MM/YYYY') = ?";
                break;
            case "QUARTER":
                condition = "TO_CHAR(H.NGAYXUATHD, 'Q/YYYY') = ?";
                break;
            case "YEAR":
                condition = "TO_CHAR(H.NGAYXUATHD, 'YYYY') = ?";
                break;
            default:
                condition = "TRUNC(H.NGAYXUATHD) = TRUNC(SYSDATE)";
                break;
        }

        String sql = "SELECT SP.TENSP, DM.TENDM, " +
                "       SUM(T.SOLUONG) AS SOLUONG_BAN, " +
                "       SUM(T.SOLUONG * T.DONGIA * (1 - NVL(T.PHANTRAMGIAM, 0)/100)) AS REVENUE, " +
                "       SUM(T.SOLUONG * NVL(T.DONGIAVON, 0)) AS COGS, " +
                "       SUM(T.SOLUONG * (T.DONGIA * (1 - NVL(T.PHANTRAMGIAM, 0)/100) - NVL(T.DONGIAVON, 0))) AS PROFIT "
                +
                "FROM (" +
                "    SELECT MADON, MASP, SOLUONG, DONGIA, PHANTRAMGIAM, DONGIAVON FROM CTDONHANG " +
                "    UNION ALL " +
                "    SELECT MADON, MASP, SOLUONG, DONGIA, 0 AS PHANTRAMGIAM, DONGIAVON FROM CTDONTUYCHINH " +
                ") T " +
                "JOIN SANPHAM SP ON T.MASP = SP.MASP " +
                "JOIN DANHMUCSP DM ON SP.MADM = DM.MADM " +
                "JOIN DONDATHANG D ON T.MADON = D.MADON " +
                "JOIN HOADON H ON H.MADON = D.MADON " +
                "WHERE NVL(H.TRANGTHAI, 'active') <> 'cancelled' AND " + condition + " " +
                "GROUP BY SP.MASP, SP.TENSP, DM.TENDM " +
                "ORDER BY PROFIT DESC, SOLUONG_BAN DESC";

        try (Connection conn = moKetNoi();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (!condition.contains("SYSDATE")) {
                pstmt.setString(1, giaTri);
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    double revenue = rs.getDouble("REVENUE");
                    double cogs = rs.getDouble("COGS");
                    double profit = rs.getDouble("PROFIT");
                    double margin = revenue > 0 ? (profit / revenue) * 100 : 0.0;
                    result.add(new String[] {
                            rs.getString("TENSP"),
                            rs.getString("TENDM"),
                            String.valueOf(rs.getInt("SOLUONG_BAN")),
                            String.format("%.0f", revenue),
                            String.format("%.0f", cogs),
                            String.format("%.0f", profit),
                            String.format("%.1f%%", margin)
                    });
                }
            }
        } catch (SQLException e) {
            handleException("getLoiNhuanSanPham", e);
        }
        return result;
    }
}
