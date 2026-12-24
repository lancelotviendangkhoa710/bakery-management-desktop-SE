package com.bakery.services.hethong;

import com.bakery.model.dao.hethong.CauHinhGioiHanDAO;
import com.bakery.model.dto.hethong.CauHinhGioiHanDTO;

import java.time.LocalDate;
import java.util.List;

/** Tầng nghiệp vụ cho chức năng cấu hình giới hạn nhận đơn. */
public class CauHinhGioiHanService {

    /** Trùng với giá trị mặc định trong TRG_KIEMSOAT_CONGSUAT_TUYCHINH. */
    private static final int GIOI_HAN_MAC_DINH = 50;

    /** Trùng với THOIGIANCHUANBI mà PROC_TAODONHANG gán cho bánh tùy chỉnh. */
    private static final int SO_NGAY_CHUAN_BI = 1;

    private final CauHinhGioiHanDAO dao;

    public CauHinhGioiHanService() {
        this(new CauHinhGioiHanDAO());
    }

    CauHinhGioiHanService(CauHinhGioiHanDAO dao) {
        this.dao = dao;
    }

    /** Trả về danh sách cấu hình hiện tại (60 bản ghi gần nhất). */
    public List<CauHinhGioiHanDTO> layDanhSachCauHinh() throws Exception {
        return dao.layDanhSachCauHinh();
    }

    /** Trả về giới hạn và số bánh đã nhận của ngày sản xuất, hoặc null nếu ngày đó chưa cấu hình. */
    public CauHinhGioiHanDTO layTheoNgay(LocalDate ngaySanXuat) throws Exception {
        return dao.layTheoNgay(ngaySanXuat);
    }

    /**
     * Lưu giới hạn cho ngày sản xuất.
     * @param ngaySanXuat ngày áp dụng giới hạn (không được là quá khứ)
     * @param gioiHanSoBanh số bánh tối đa (phải > 0)
     */
    public void luuCauHinh(LocalDate ngaySanXuat, int gioiHanSoBanh) throws Exception {
        if (ngaySanXuat == null) {
            throw new IllegalArgumentException("Ngày sản xuất không được để trống.");
        }
        if (gioiHanSoBanh <= 0) {
            throw new IllegalArgumentException("Giới hạn phải là số nguyên dương.");
        }
        dao.luuCauHinh(ngaySanXuat, gioiHanSoBanh);
    }

    /**
     * Kiểm tra năng lực sản xuất còn đủ để nhận thêm đơn (fail-fast trước khi ghi DB).
     * Năng lực tính theo ngày sản xuất, tức ngày nhận trừ thời gian chuẩn bị.
     * Ngày chưa cấu hình dùng giới hạn mặc định, giống trigger trong CSDL.
     *
     * @param ngayNhan    ngày khách hẹn nhận bánh
     * @param soBanhDatThem số bánh tùy chỉnh trong đơn mới
     * @throws Exception nếu không đủ năng lực — thông báo tiếng Việt thân thiện
     */
    public void kiemTraNangLuc(LocalDate ngayNhan, int soBanhDatThem) throws Exception {
        if (ngayNhan == null) return; // defensive — để DB xử lý
        CauHinhGioiHanDTO cauHinh = dao.layTheoNgay(ngayNhan.minusDays(SO_NGAY_CHUAN_BI));
        int slotsConTrong = cauHinh == null
                ? GIOI_HAN_MAC_DINH
                : cauHinh.getGioiHanSoBanh() - cauHinh.getSoBanhDaNhan();
        String ngay = ngayNhan.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        if (slotsConTrong <= 0) {
            throw new Exception("Xưởng bánh đã kín đơn cho ngày nhận " + ngay
                    + ". Vui lòng chọn ngày khác hoặc giảm số lượng bánh tùy chỉnh.");
        }
        if (soBanhDatThem > slotsConTrong) {
            throw new Exception("Xưởng bánh chỉ còn " + slotsConTrong + " suất cho ngày nhận " + ngay
                    + " (bạn đặt " + soBanhDatThem + " bánh). "
                    + "Vui lòng chọn ngày khác hoặc giảm số lượng.");
        }
    }
}
