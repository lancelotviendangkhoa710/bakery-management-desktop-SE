package com.bakery.views.controllers.banhang;

import com.bakery.utils.CurrencyFormatter;
import com.bakery.utils.DialogHelper;
import com.bakery.utils.QRGenerator;
import com.bakery.views.interfaces.banhang.IDonHangDialogFactory;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.web.WebView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import com.bakery.model.dto.hethong.CauHinhGioiHanDTO;
import com.bakery.services.hethong.CauHinhGioiHanService;
import com.bakery.services.khachhang.KhachHangService;
import com.bakery.model.dto.khachhang.KhachHangDTO;
import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Dialog factory + FXML controller cho luong tao don hang.
 * Presenter chi biet IOrderDialogFactory va khong phu thuoc framework UI.
 */
public class TaoDonHangViewFXMLController implements IDonHangDialogFactory {
    private static final Logger LOGGER = Logger.getLogger(TaoDonHangViewFXMLController.class.getName());

    @FXML private Label lblStep;
    @FXML private VBox dsMonTrongGio;
    @FXML private VBox dsMonThanhToan;
    @FXML private Label lblTongDuKien;
    @FXML private VBox step1Panel;
    @FXML private VBox step2Panel;
    @FXML private Button btnBack;
    @FXML private Button btnNext;
    @FXML private Button btnConfirm;

    @FXML private TextField txtSDT;
    @FXML private Label lblKhachInfo;

    @FXML private Label lblTongTien;
    @FXML private ToggleButton btnImmediateFlow;
    @FXML private ToggleButton btnPreorderFlow;

    @FXML private VBox panelImmediate;
    @FXML private ToggleButton btnCash;
    @FXML private ToggleButton btnTransfer;
    @FXML private VBox panelTienMat;
    @FXML private TextField txtKhachDua;
    @FXML private Label lblTienThua;
    @FXML private VBox panelQR;
    @FXML private WebView imgQR;
    @FXML private Label lblQRAmount;

    @FXML private VBox panelPreorder;
    @FXML private DatePicker dpNgayGiao;
    @FXML private ComboBox<String> cbGioGiao;
    @FXML private TextField txtDiaChiGiao;
    @FXML private ToggleButton btnFullPay;
    @FXML private ToggleButton btnDeposit;
    @FXML private TextField txtTienCoc;
    @FXML private Label lblCocToiThieu;
    @FXML private Label lblNangLuc;
    @FXML private Label lblDocChuKhachDua;  // đọc số tiền khách đưa bằng chữ
    @FXML private Label lblDocChuTienCoc;   // đọc số tiền cọc bằng chữ

    private final CauHinhGioiHanService cauHinhGioiHanService = new CauHinhGioiHanService();

    private Window ownerWindow;
    private Stage dialogStage;

    private double tongTienPhaiTra;
    private double tongTienDuKien;
    private double tyLeGiam;
    private IDonHangDialogFactory.GioHang gioHang;
    private IDonHangDialogFactory.TraCuuKhachHang customerLookup;
    private IDonHangDialogFactory.YeuCauDonHang result = IDonHangDialogFactory.YeuCauDonHang.cancelled();

    private Integer maKH;
    private String tenKhach = "Khach vang lai";
    private String soDienThoai = "";

    private static final NumberFormat FMT_TIEN = NumberFormat.getNumberInstance(Locale.of("vi", "VN"));

    static {
        FMT_TIEN.setMaximumFractionDigits(0);
    }

    public void setOwnerWindow(Window ownerWindow) {
        this.ownerWindow = ownerWindow;
    }

    @FXML
    private void initialize() {
        if (imgQR != null) imgQR.setContextMenuEnabled(false);
        if (cbGioGiao != null && cbGioGiao.getItems().isEmpty()) {
            for (int h = 7; h <= 21; h++) {
                cbGioGiao.getItems().add(String.format("%02d:00", h));
                if (h < 21) {
                    cbGioGiao.getItems().add(String.format("%02d:30", h));
                }
            }
            cbGioGiao.setValue("09:00");
        }

        if (txtKhachDua != null) {
            CurrencyFormatter.apDungDinhDangNhapTien(txtKhachDua);
            txtKhachDua.textProperty().addListener((obs, oldVal, newVal) -> {
                capNhatHienThiThanhToan();
                if (lblDocChuKhachDua != null) {
                    long v = CurrencyFormatter.parse(newVal).longValue();
                    lblDocChuKhachDua.setText(v > 0 ? CurrencyFormatter.docSoTien(v) : "");
                }
            });
        }
        if (txtSDT != null) {
            txtSDT.textProperty().addListener((obs, cu, moi) -> {
                if (maKH != null && !moi.trim().equals(soDienThoai)) {
                    maKH = null;
                    tenKhach = "Khách vãng lai";
                    soDienThoai = "";
                    tyLeGiam = 0;
                    lblKhachInfo.setText("Tìm lại thành viên để áp dụng giảm giá");
                    capNhatTongSauGiam();
                }
            });
        }
        if (txtTienCoc != null) {
            CurrencyFormatter.apDungDinhDangNhapTien(txtTienCoc);
            txtTienCoc.textProperty().addListener((obs, oldVal, newVal) -> {
                capNhatHienThiThanhToan();
                if (lblDocChuTienCoc != null) {
                    long v = CurrencyFormatter.parse(newVal).longValue();
                    lblDocChuTienCoc.setText(v > 0 ? CurrencyFormatter.docSoTien(v) : "");
                }
            });
        }
        // Listener đổi ngày giao → cập nhật biến đếm năng lực sản xuất
        if (dpNgayGiao != null) {
            dpNgayGiao.valueProperty().addListener((obs, oldVal, ngayMoi) -> capNhatNangLuc(ngayMoi));
        }
    }

    /** Truy vấn và hiển thị năng lực sản xuất cho ngày giao đã chọn (ngaySanXuat = ngayGiao - 1). */
    private void capNhatNangLuc(LocalDate ngayGiao) {
        if (lblNangLuc == null || ngayGiao == null) return;
        // Giả định chuẩn bị 1 ngày → sản xuất ngày trước ngày giao
        LocalDate ngaySanXuat = ngayGiao.minusDays(1);
        try {
            CauHinhGioiHanDTO nangLuc = cauHinhGioiHanService.layTheoNgay(ngaySanXuat);
            if (nangLuc == null) {
                lblNangLuc.setText("⚠ Chưa cài giới hạn cho ngày SX " + ngaySanXuat);
                lblNangLuc.getStyleClass().setAll("lbl-warning");
                if (btnConfirm != null) btnConfirm.setDisable(false);
                return;
            }
            int daNhan = nangLuc.getSoBanhDaNhan();
            int gioi = nangLuc.getGioiHanSoBanh();
            boolean day = daNhan >= gioi;
            lblNangLuc.setText(String.format("📦 %d/%d bánh%s", daNhan, gioi, day ? " — ĐẦY" : ""));
            lblNangLuc.getStyleClass().setAll(day ? "lbl-danger" : "lbl-success");
            if (btnConfirm != null) btnConfirm.setDisable(day);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Không tải được năng lực sản xuất", e);
            lblNangLuc.setText("");
        }
    }

    @Override
    public IDonHangDialogFactory.YeuCauDonHang showCreateOrderDialog(double tongTienPhaiTra, IDonHangDialogFactory.TraCuuKhachHang customerLookup) {
        return showCreateOrderDialog(tongTienPhaiTra, customerLookup, null);
    }

    @Override
    public IDonHangDialogFactory.YeuCauDonHang showCreateOrderDialog(double tongTienPhaiTra,
            IDonHangDialogFactory.TraCuuKhachHang customerLookup, IDonHangDialogFactory.GioHang gioHang) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/banhang/TaoDonHangDialog.fxml"));
            Parent root = loader.load();
            TaoDonHangViewFXMLController controller = loader.getController();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (ownerWindow != null) {
                stage.initOwner(ownerWindow);
            }

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/css/bakery.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            stage.setTitle("Tao don hang");
            stage.setScene(scene);
            stage.setMinWidth(600);
            stage.setMinHeight(550);
            controller.gioHang = gioHang;
            controller.khoiTaoDialog(stage, tongTienPhaiTra, customerLookup);
            stage.showAndWait();

            return controller.result == null ? IDonHangDialogFactory.YeuCauDonHang.cancelled() : controller.result;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Loi mo dialog tao don hang", e);
            return IDonHangDialogFactory.YeuCauDonHang.cancelled();
        }
    }

    @Override
    public boolean showPaymentConfirmation(int maDon, double tongTien, double daCoc, double conLai) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/banhang/ThanhToanDialog.fxml"));
            Parent root = loader.load();
            ThanhToanDialogViewFXMLController controller = loader.getController();
            controller.initData(maDon, tongTien, daCoc, conLai);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (ownerWindow != null) {
                stage.initOwner(ownerWindow);
            }

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/css/bakery.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            stage.setTitle("Xac nhan thanh toan");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
            return controller.isConfirmed();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Loi mo dialog xac nhan thanh toan", e);
            return false;
        }
    }

    @Override
    public IDonHangDialogFactory.YeuCauHuyDonHang showCancelOrderDialog(int maDon, double depositAmount) {
        try {
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (ownerWindow != null) stage.initOwner(ownerWindow);
            stage.setTitle("Hủy đơn hàng #" + maDon);

            VBox root = new VBox(15);
            root.setPadding(new javafx.geometry.Insets(25));
            root.getStyleClass().add("bg-surface");
            root.setPrefWidth(450);

            // Tiêu đề — dùng CSS class thay vì inline style (fix UI spec VI3)
            Label lblTitle = new Label("Hủy đơn và hoàn cọc");
            lblTitle.getStyleClass().add("lbl-title-dialog");

            Label lblInfo = new Label("Số tiền khách đã đặt cọc: " + dinhDangTien(depositAmount));
            lblInfo.getStyleClass().add("lbl-body");

            VBox inputGroup1 = new VBox(8);
            Label lblReason = new Label("Lý do hủy đơn: *");
            lblReason.getStyleClass().add("lbl-body-bold");
            TextField txtReason = new TextField();
            txtReason.setPromptText("Nhập lý do hủy (ví dụ: Khách đổi ý, Hết nguyên liệu...)");
            txtReason.getStyleClass().add("text-field");
            inputGroup1.getChildren().addAll(lblReason, txtReason);

            VBox inputGroup2 = new VBox(8);
            Label lblRefund = new Label("Số tiền hoàn trả cho khách:");
            lblRefund.getStyleClass().add("lbl-body-bold");
            TextField txtRefund = new TextField(String.valueOf((long) depositAmount));
            txtRefund.setPromptText("Nhập số tiền hoàn trả...");
            txtRefund.getStyleClass().add("text-field");
            inputGroup2.getChildren().addAll(lblRefund, txtRefund);

            Label lblPhuongThucHoan = new Label("Phương thức hoàn tiền (nếu có):");
            lblPhuongThucHoan.getStyleClass().add("lbl-body-bold");
            ComboBox<String> cmbPhuongThucHoan = new ComboBox<>();
            cmbPhuongThucHoan.getItems().addAll("Tiền mặt", "Chuyển khoản");
            cmbPhuongThucHoan.setPromptText("Chọn phương thức đã hoàn cho khách");
            cmbPhuongThucHoan.getStyleClass().add("combo-box");
            cmbPhuongThucHoan.setMaxWidth(Double.MAX_VALUE);
            Label lblLuuYHoanTien = new Label("Chỉ xác nhận sau khi đã trả tiền cho khách. Tiền mặt trừ két của ca; chuyển khoản không trừ két.");
            lblLuuYHoanTien.setWrapText(true);
            lblLuuYHoanTien.getStyleClass().add("lbl-body");
            inputGroup2.getChildren().addAll(lblPhuongThucHoan, cmbPhuongThucHoan, lblLuuYHoanTien);

            final IDonHangDialogFactory.YeuCauHuyDonHang[] finalResult = {IDonHangDialogFactory.YeuCauHuyDonHang.cancelled()};

            Button btnSubmit = new Button("✓ Xác nhận hủy đơn");
            btnSubmit.getStyleClass().add("btn-danger");
            btnSubmit.setMaxWidth(Double.MAX_VALUE);
            btnSubmit.setPrefHeight(40);
            btnSubmit.setOnAction(e -> {
                if (txtReason.getText().trim().isEmpty()) {
                    hienThiLoiValidate("Vui lòng nhập lý do hủy đơn.");
                    return;
                }
                double refund = parseTien(txtRefund.getText());
                if (!Double.isFinite(refund) || refund < 0 || refund > depositAmount) {
                    hienThiLoiValidate("Tiền hoàn phải từ 0 đến số tiền đã cọc.");
                    return;
                }
                if (refund > 0 && cmbPhuongThucHoan.getValue() == null) {
                    hienThiLoiValidate("Vui lòng chọn phương thức hoàn tiền.");
                    return;
                }
                finalResult[0] = new IDonHangDialogFactory.YeuCauHuyDonHang(true,
                        txtReason.getText().trim(), refund, cmbPhuongThucHoan.getValue());
                stage.close();
            });

            Button btnClose = new Button("Đóng / Bỏ qua");
            btnClose.getStyleClass().add("btn-secondary");
            btnClose.setMaxWidth(Double.MAX_VALUE);
            btnClose.setPrefHeight(40);
            btnClose.setOnAction(e -> stage.close());

            root.getChildren().addAll(lblTitle, lblInfo, inputGroup1, inputGroup2, btnSubmit, btnClose);

            Scene scene = new Scene(root);
            URL cssUrl = getClass().getResource("/css/bakery.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

            stage.setScene(scene);
            stage.showAndWait();
            return finalResult[0];
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Loi mo dialog huy don hang", e);
            return IDonHangDialogFactory.YeuCauHuyDonHang.cancelled();
        }
    }

    private void khoiTaoDialog(Stage stage, double tongTien, IDonHangDialogFactory.TraCuuKhachHang lookup) {
        this.dialogStage = stage;
        this.tongTienDuKien = gioHang == null ? tongTien : gioHang.tinhTongTien();
        this.tongTienPhaiTra = tongTienDuKien;
        this.tyLeGiam = 0;
        this.customerLookup = lookup;
        this.result = IDonHangDialogFactory.YeuCauDonHang.cancelled();

        this.maKH = null;
        this.tenKhach = "Khach vang lai";
        this.soDienThoai = "";

        lblStep.setText("Buoc 1 / 2");
        hienStep1();

        lblTongTien.setText(dinhDangTien(tongTienPhaiTra));
        lblKhachInfo.setText("Chua xac dinh - se tao don vang lai");
        lblKhachInfo.getStyleClass().setAll("lbl-muted");
        txtSDT.clear();

        btnImmediateFlow.setSelected(true);
        btnPreorderFlow.setSelected(false);
        onChonLoaiDon();

        btnCash.setSelected(true);
        btnTransfer.setSelected(false);
        onChonHinhThuc();

        btnDeposit.setSelected(true);
        btnFullPay.setSelected(false);
        if (dpNgayGiao != null) {
            dpNgayGiao.setValue(LocalDate.now().plusDays(1));
        }
        onChonKieuCoc();
        hienThiGioHang();
    }

    private void hienThiGioHang() {
        if (gioHang == null || dsMonTrongGio == null) return;
        dsMonTrongGio.getChildren().clear();
        dsMonThanhToan.getChildren().clear();
        var dsMon = gioHang.layCacMon();
        for (VBox dsHienThi : java.util.List.of(dsMonTrongGio, dsMonThanhToan)) {
            for (int i = 0; i < dsMon.size(); i++) {
                final int viTri = i;
                var mon = dsMon.get(i);
                Label ten = new Label(mon.ten());
                ten.setWrapText(true);
                ten.setMinWidth(0);
                ten.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(ten, Priority.ALWAYS);
                Button tru = new Button("−");
                tru.getStyleClass().add("checkout-qty-button");
                tru.setOnAction(e -> { gioHang.thayDoiSoLuong(viTri, -1); hienThiGioHang(); });
                Button cong = new Button("+");
                cong.getStyleClass().add("checkout-qty-button");
                cong.setOnAction(e -> { gioHang.thayDoiSoLuong(viTri, 1); hienThiGioHang(); });
                Label soLuong = new Label(String.valueOf(mon.soLuong()));
                soLuong.getStyleClass().add("checkout-quantity");
                Label gia = new Label(dinhDangTien(mon.donGia() * mon.soLuong()));
                gia.getStyleClass().add("checkout-price");
                HBox dong = new HBox(8, ten, tru, soLuong, cong, gia);
                dong.setAlignment(Pos.CENTER_LEFT);
                dong.getStyleClass().add("checkout-item");
                dsHienThi.getChildren().add(dong);
            }
        }
        tongTienDuKien = gioHang.tinhTongTien();
        lblTongDuKien.setText("Tổng dự kiến: " + dinhDangTien(tongTienDuKien));
        btnNext.setDisable(dsMon.isEmpty());
        btnConfirm.setDisable(dsMon.isEmpty());
        capNhatTongSauGiam();
    }

    @FXML
    private void onThemMon() {
        if (gioHang == null) return;
        var dsMon = gioHang.layMonCoTheThem();
        if (dsMon.isEmpty()) { hienThiLoiValidate("Không có món còn hàng."); return; }
        ChoiceDialog<IDonHangDialogFactory.MonCoTheThem> chon = new ChoiceDialog<>(dsMon.get(0), dsMon);
        chon.setTitle("Thêm món");
        chon.setHeaderText("Chọn món muốn thêm vào đơn");
        if (dialogStage != null) chon.initOwner(dialogStage);
        DialogHelper.applyBakeryTheme(chon);
        chon.showAndWait().ifPresent(mon -> { gioHang.themMon(mon.maSP()); hienThiGioHang(); });
    }

    private void capNhatTongSauGiam() {
        tongTienPhaiTra = Math.round(tongTienDuKien * (1 - tyLeGiam));
        lblTongTien.setText(dinhDangTien(tongTienPhaiTra));
        onChonKieuCoc();
    }

    @FXML
    private void onTimKhach() {
        String sdt = txtSDT.getText() == null ? "" : txtSDT.getText().trim();
        if (sdt.isEmpty()) {
            maKH = null;
            tenKhach = "Khach vang lai";
            soDienThoai = "";
            lblKhachInfo.setText("Khong co SDT - don vang lai");
            lblKhachInfo.getStyleClass().setAll("lbl-muted");
            tyLeGiam = 0;
            capNhatTongSauGiam();
            return;
        }

        if (customerLookup == null) {
            maKH = null;
            tenKhach = "Khach vang lai";
            soDienThoai = sdt;
            lblKhachInfo.setText("Khong tim thay khach hang");
            lblKhachInfo.getStyleClass().setAll("lbl-danger");
            return;
        }

        try {
            String[] info = customerLookup.lookup(sdt);
            if (info != null && info.length >= 2) {
                maKH = Integer.parseInt(info[0]);
                tenKhach = info[1];
                soDienThoai = sdt;
                tyLeGiam = info.length >= 3 ? Double.parseDouble(info[2]) / 100.0 : 0;
                lblKhachInfo.setText(tenKhach + " - Giảm " + Math.round(tyLeGiam * 100) + "%");
                capNhatTongSauGiam();
                lblKhachInfo.getStyleClass().setAll("lbl-success");
            } else {
                tyLeGiam = 0;
                capNhatTongSauGiam();
                maKH = null;
                tenKhach = "Khach chua dang ky";
                soDienThoai = sdt;
                lblKhachInfo.setText("Khong tim thay - dat don vang lai");
                lblKhachInfo.getStyleClass().setAll("lbl-danger");
            }
        } catch (Exception e) {
            tyLeGiam = 0;
            capNhatTongSauGiam();
            maKH = null;
            tenKhach = "Khach vang lai";
            soDienThoai = sdt;
            lblKhachInfo.setText("Khong tim thay - dat don vang lai");
            lblKhachInfo.getStyleClass().setAll("lbl-danger");
        }
    }

    @FXML
    private void onThemKhachHang() {
        moDialogKhachHang(null);
    }

    @FXML
    private void onSuaKhachHang() {
        if (maKH == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Vui lòng tìm khách hàng trước khi sửa.");
            DialogHelper.applyBakeryTheme(alert);
            alert.showAndWait();
            return;
        }
        
        try {
            KhachHangService service = new KhachHangService();
            KhachHangDTO fullKh = service.timKhachHangTheoSoDienThoai(soDienThoai);
            moDialogKhachHang(fullKh);
        } catch (Exception e) {
            hienThiLoiValidate("Không thể tải thông tin khách hàng: " + e.getMessage());
        }
    }

    private void moDialogKhachHang(KhachHangDTO kh) {
        try {
            java.net.URL fxmlUrl = getClass().getResource("/fxml/khachhang/KhachHangDialog.fxml");
            if (fxmlUrl == null) throw new RuntimeException("Không tìm thấy KhachHangDialog.fxml");
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(fxmlUrl);
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());

            // Load CSS để dialog hiển thị đúng style (dialog-header, btn-success, v.v.)
            java.net.URL cssUrl = getClass().getResource("/css/bakery.css");
            if (cssUrl != null) scene.getStylesheets().add(cssUrl.toExternalForm());

            KhachHangDialogViewFXMLController controller = loader.getController();
            if (kh != null) {
                controller.khoiTaoChinhSua(kh);
            }

            Stage dialog = new Stage();
            dialog.setTitle(kh == null ? "3K Bakery - Thêm Khách Hàng" : "3K Bakery - Sửa Khách Hàng");
            dialog.setScene(scene);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(lblKhachInfo.getScene().getWindow());
            dialog.setResizable(false);
            dialog.showAndWait();

            KhachHangDTO kq = controller.getKetQua();
            if (kq != null) {
                this.maKH = kq.getMaKH();
                this.tenKhach = kq.getHoTen();
                this.soDienThoai = kq.getSdt();
                txtSDT.setText(this.soDienThoai);
                onTimKhach();
            }
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Lỗi mở dialog: " + ex.getMessage());
            DialogHelper.applyBakeryTheme(alert);
            alert.showAndWait();
        }
    }

    @FXML
    private void onNext() {
        hienStep2();
    }

    @FXML
    private void onBack() {
        hienStep1();
    }

    @FXML
    private void onConfirm() {
        if (gioHang != null && gioHang.layCacMon().isEmpty()) {
            hienThiLoiValidate("Đơn hàng phải có ít nhất một món.");
            return;
        }
        if (btnImmediateFlow.isSelected()) {
            xuLyXacNhanThanhToanNgay();
            return;
        }
        xuLyXacNhanDatTruoc();
    }

    @FXML
    private void onChonLoaiDon() {
        if (!btnImmediateFlow.isSelected() && !btnPreorderFlow.isSelected()) {
            btnImmediateFlow.setSelected(true);
        }
        boolean isImmediate = btnImmediateFlow.isSelected();
        panelImmediate.setManaged(isImmediate);
        panelImmediate.setVisible(isImmediate);
        panelPreorder.setManaged(!isImmediate);
        panelPreorder.setVisible(!isImmediate);
        capNhatHienThiThanhToan();
    }

    @FXML
    private void onChonHinhThuc() {
        if (!btnCash.isSelected() && !btnTransfer.isSelected()) {
            btnCash.setSelected(true);
        }
        capNhatHienThiThanhToan();
    }

    @FXML
    private void onChonKieuCoc() {
        if (!btnFullPay.isSelected() && !btnDeposit.isSelected()) {
            btnDeposit.setSelected(true);
        }

        double minCoc = Math.ceil(tongTienPhaiTra * 0.5);
        lblCocToiThieu.setText("(tối thiểu " + dinhDangTien(minCoc) + ")");
        if (btnFullPay.isSelected()) {
            txtTienCoc.setText(CurrencyFormatter.formatSoThuan((long) tongTienPhaiTra));
            txtTienCoc.setDisable(true);
        } else {
            txtTienCoc.setText(CurrencyFormatter.formatSoThuan((long) minCoc));
            txtTienCoc.setDisable(false);
        }
        capNhatHienThiThanhToan();
    }

    private void xuLyXacNhanThanhToanNgay() {
        double soTienKhachDua = tongTienPhaiTra;
        String hinhThucThanhToan;

        if (btnCash.isSelected()) {
            hinhThucThanhToan = "Tiền mặt";
            soTienKhachDua = parseTien(txtKhachDua.getText());
            if (soTienKhachDua < tongTienPhaiTra) {
                hienThiLoiValidate("So tien khach dua chua du.");
                return;
            }
        } else {
            hinhThucThanhToan = "Chuyển khoản";
        }

        result = new IDonHangDialogFactory.YeuCauDonHang(
                true,
                maKH,
                tenKhach,
                soDienThoai,
                IDonHangDialogFactory.LoaiDonHang.IMMEDIATE,
                hinhThucThanhToan,
                soTienKhachDua,
                LocalDateTime.now(),
                "",
                tongTienPhaiTra,
                tyLeGiam
        );
        dongDialog();
    }

    private void xuLyXacNhanDatTruoc() {
        LocalDate ngay = dpNgayGiao.getValue();
        String gio = cbGioGiao.getValue();
        // Kiểm tra năng lực một lần nữa trước khi submit (Fail-Fast)
        capNhatNangLuc(ngay);
        if (btnConfirm != null && btnConfirm.isDisable()) {
            hienThiLoiValidate("Ngày sản xuất " + (ngay != null ? ngay.minusDays(1) : "") + " đã đạt công suất tối đa. Vui lòng chọn ngày giao khác.");
            return;
        }

        if (ngay == null || gio == null || gio.isBlank()) {
            hienThiLoiValidate("Vui long chon ngay gio nhan banh.");
            return;
        }

        LocalDateTime ngayGioNhan;
        try {
            ngayGioNhan = LocalDateTime.of(ngay, LocalTime.parse(gio));
        } catch (DateTimeParseException e) {
            hienThiLoiValidate("Gio nhan banh khong hop le.");
            return;
        }

        if (ngayGioNhan.isBefore(LocalDateTime.now())) {
            hienThiLoiValidate("Ngay gio nhan banh khong duoc nam trong qua khu.");
            return;
        }

        String diaChi = txtDiaChiGiao.getText() == null ? "" : txtDiaChiGiao.getText().trim();
        if (diaChi.isEmpty()) {
            hienThiLoiValidate("Bat buoc nhap dia chi giao banh.");
            return;
        }

        double tienCoc = parseTien(txtTienCoc.getText());
        double minCoc = Math.ceil(tongTienPhaiTra * 0.5);
        if (tienCoc < minCoc) {
            hienThiLoiValidate("Tiền cọc phải tối thiểu 50% (" + dinhDangTien(minCoc) + ").");
            return;
        }
        if (tienCoc > tongTienPhaiTra) {
            hienThiLoiValidate("Tiền cọc không được vượt tổng tiền cần trả.");
            return;
        }

        String hinhThucThanhToan;
        double soTienKhachDua = tienCoc;

        if (btnCash.isSelected()) {
            hinhThucThanhToan = "Tiền mặt";
            soTienKhachDua = parseTien(txtKhachDua.getText());
            if (soTienKhachDua < tienCoc) {
                hienThiLoiValidate("Số tiền khách đưa chưa đủ để đặt cọc.");
                return;
            }
        } else {
            hinhThucThanhToan = "Chuyển khoản";
        }

        result = new IDonHangDialogFactory.YeuCauDonHang(
                true,
                maKH,
                tenKhach,
                soDienThoai,
                IDonHangDialogFactory.LoaiDonHang.PREORDER,
                hinhThucThanhToan,
                soTienKhachDua,
                ngayGioNhan,
                diaChi,
                tienCoc,
                tyLeGiam
        );
        dongDialog();
    }

    private void capNhatHienThiThanhToan() {
        boolean isCash = btnCash.isSelected();
        panelTienMat.setVisible(isCash);
        panelTienMat.setManaged(isCash);
        panelQR.setVisible(!isCash);
        panelQR.setManaged(!isCash);

        double amountToPay = tongTienPhaiTra;
        if (btnPreorderFlow.isSelected()) {
            amountToPay = parseTien(txtTienCoc.getText());
        }

        if (isCash) {
            double khachDua = parseTien(txtKhachDua.getText());
            double chenhLech = khachDua - amountToPay;
            if (chenhLech >= 0) {
                lblTienThua.setText(dinhDangTien(chenhLech));
                lblTienThua.getStyleClass().setAll("lbl-tien-thua-success");
            } else {
                lblTienThua.setText("Thiếu " + dinhDangTien(-chenhLech));
                lblTienThua.getStyleClass().setAll("lbl-tien-thua-danger");
            }
        } else {
            lblQRAmount.setText(dinhDangTien(amountToPay));
            imgQR.getEngine().loadContent(taoQrImage(amountToPay, "DonHang"));
        }
    }

    private String taoQrImage(double amount, String orderId) {
        try {
            String qrUrl = QRGenerator.generateDefaultQRUrl(amount, orderId);
            if (qrUrl == null || qrUrl.isBlank()) {
                return "";
            }
            return "<html><body marginwidth=\"0\" marginheight=\"0\"><img width=\"160\" height=\"160\" src=\""
                    + qrUrl.replace("&", "&amp;") + "\"></body></html>";
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Loi tao ma QR thanh toan", e);
            return "";
        }
    }

    private double parseTien(String value) {
        return CurrencyFormatter.parse(value).doubleValue();
    }

    private String dinhDangTien(double amount) {
        return FMT_TIEN.format(Math.round(amount)) + " d";
    }

    private void hienStep1() {
        lblStep.setText("Buoc 1 / 2");
        step1Panel.setVisible(true);
        step1Panel.setManaged(true);
        step2Panel.setVisible(false);
        step2Panel.setManaged(false);
        btnBack.setDisable(true);
        btnBack.setVisible(true);
        btnNext.setVisible(true);
        btnConfirm.setVisible(false);
    }

    private void hienStep2() {
        lblStep.setText("Buoc 2 / 2");
        step1Panel.setVisible(false);
        step1Panel.setManaged(false);
        step2Panel.setVisible(true);
        step2Panel.setManaged(true);
        btnBack.setDisable(false);
        btnBack.setVisible(true);
        btnNext.setVisible(false);
        btnConfirm.setVisible(true);
    }

    private void dongDialog() {
        if (dialogStage != null) {
            dialogStage.close();
        }
    }

    private void hienThiLoiValidate(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (dialogStage != null) {
            alert.initOwner(dialogStage);
        }
        alert.setHeaderText("Du lieu khong hop le");
        alert.setContentText(message);
        DialogHelper.applyBakeryTheme(alert);
        alert.showAndWait();
    }
}
