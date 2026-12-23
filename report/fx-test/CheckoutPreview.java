import com.bakery.views.controllers.banhang.TaoDonHangViewFXMLController;
import com.bakery.views.interfaces.banhang.IDonHangDialogFactory;
import javafx.application.Platform;
import java.util.List;
public class CheckoutPreview {
 public static void main(String[] args) {
  Platform.startup(() -> {
   IDonHangDialogFactory.GioHang cart = new IDonHangDialogFactory.GioHang() {
    int qty = 7;
    public List<IDonHangDialogFactory.MonTrongGio> layCacMon() { return List.of(new IDonHangDialogFactory.MonTrongGio("Bánh Sinh Nhật Kem Bơ",qty,92000),new IDonHangDialogFactory.MonTrongGio("Cupcake Dâu Tây",2,3000)); }
    public List<IDonHangDialogFactory.MonCoTheThem> layMonCoTheThem() { return List.of(); }
    public void thayDoiSoLuong(int i,int d) { qty += d; }
    public void themMon(int id) { }
    public double tinhTongTien() { return 704550; }
   };
   new TaoDonHangViewFXMLController().showCreateOrderDialog(704550, s -> null, cart);
   Platform.exit();
  });
 }
}
