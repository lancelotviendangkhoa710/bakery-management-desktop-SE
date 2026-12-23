import com.bakery.services.banhang.DonHangService;
import com.bakery.utils.DBConnect;
public class LiveReadOnly {
 public static void main(String[] x) throws Exception {
  var s=new DonHangService(); int cash=s.layMaPTTTTheoHinhThuc("Tiền mặt"), bank=s.layMaPTTTTheoHinhThuc("Chuyển khoản");
  if(cash<=0 || bank<=0 || cash==bank)throw new AssertionError("Payment methods not found");
  try(var c=DBConnect.getConnection();var st=c.createStatement();var rs=st.executeQuery("SELECT COUNT(*) FROM VW_DANHSACHDONHANG")) { if(!rs.next())throw new AssertionError(); System.out.println("PASS live read-only connection, order view, cash and transfer methods; orders="+rs.getInt(1)); }
 }
}
