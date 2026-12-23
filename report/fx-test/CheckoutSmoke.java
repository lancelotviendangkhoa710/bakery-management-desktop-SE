import com.bakery.views.controllers.banhang.TaoDonHangViewFXMLController;
import com.bakery.views.interfaces.banhang.IDonHangDialogFactory;
import javafx.application.Platform;
import javafx.stage.Window;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.*;
import java.util.concurrent.*;
public class CheckoutSmoke {
 static volatile Throwable error;
 static class Cart implements IDonHangDialogFactory.GioHang {
  int qty=1;
  public List<IDonHangDialogFactory.MonTrongGio> layCacMon(){return qty>0?List.of(new IDonHangDialogFactory.MonTrongGio("Banh thu",qty,27000)):List.of();}
  public List<IDonHangDialogFactory.MonCoTheThem> layMonCoTheThem(){return List.of(new IDonHangDialogFactory.MonCoTheThem(1,"Banh thu",27000));}
  public void thayDoiSoLuong(int i,int d){qty+=d;}
  public void themMon(int id){qty++;}
  public double tinhTongTien(){return qty*29295;}
 }
 public static void main(String[] args) throws Exception {
  CountDownLatch done=new CountDownLatch(1);
  Platform.startup(()->{
   Cart cart=new Cart();
   Platform.runLater(()->{
    Stage stage=null;
    try {
     stage=(Stage)Window.getWindows().stream().filter(Window::isShowing).findFirst().orElseThrow();
     Parent root=stage.getScene().getRoot();
     ((Button)root.lookup("#btnNext")).fire();
     TextField phone=(TextField)root.lookup("#txtSDT"); phone.setText("123"); phone.fireEvent(new javafx.event.ActionEvent());
     VBox lines=(VBox)root.lookup("#dsMonThanhToan"); HBox row=(HBox)lines.getChildren().get(0);
     Button plus=(Button)row.getChildren().stream().filter(n->n instanceof Button b && b.getText().equals("+")).findFirst().orElseThrow(); plus.fire();
     String total=((Label)root.lookup("#lblTongTien")).getText();
     if(cart.qty!=2 || !total.replaceAll("[^0-9]","").equals("52731")) throw new AssertionError("Sai tong/so luong: "+total+" qty="+cart.qty);
     ((ToggleButton)root.lookup("#btnTransfer")).fire();
     ((Button)root.lookup("#btnConfirm")).fire();
    } catch(Throwable t){error=t;if(stage!=null)stage.close();}
   });
   try {
    var result=new TaoDonHangViewFXMLController().showCreateOrderDialog(29295,s->new String[]{"1","Thanh vien","10"},cart);
    if(error==null && (!result.confirmed() || result.maKH()!=1 || cart.qty!=2 || result.soTienKhachDua()!=52731)) throw new AssertionError("Sai ket qua thanh toan: "+result);
   } catch(Throwable t){error=t;} finally {done.countDown();}
  });
  if(!done.await(30,TimeUnit.SECONDS)) throw new AssertionError("Timeout");
  Platform.exit();
  if(error!=null)throw new RuntimeException(error);
  System.out.println("PASS JavaFX cart quantity, member discount, transfer and confirmation");
 }
}
