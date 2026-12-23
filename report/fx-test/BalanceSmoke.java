import com.bakery.services.banhang.*;
import com.bakery.model.dto.banhang.*;
import com.bakery.utils.SessionContext;
import java.time.LocalDateTime;
import java.util.*;
public class BalanceSmoke {
 public static void main(String[] a) throws Exception {
  var req=new YeuCauTaoDonHangDTO(); req.setMaNVLap(1); req.setMaTrangThai(2); req.setHinhThucNhan(2);
  req.setNgayGioNhanBanh(LocalDateTime.now().plusDays(2)); req.setDiaChiGiao("Dia chi kiem thu");
  req.setPhanTramGiamGia(.1); req.setTienDaCoc(26366);
  req.setItems(List.of(new YeuCauChiTietDonHangDTO(21,1,27000,false,"","")));
  var service=new QuanLyDonHangService(); int id=service.taoDonHang(req); var don=service.layTomTatDonHang(id);
  SessionContext.createSession(new SessionContext.AuthSession(1,1,"test","test","test",Set.of()));
  SessionContext.getInstance().moCa(22);
  var hd=new ThanhToanService().chotHoaDonDatHang(don);
  if(hd==null || hd.getTongTienThanhToan().doubleValue()!=0) throw new AssertionError("Sai tien con lai");
  System.out.println("PASS balance after 10% discount and deposit: "+hd.getTongTienThanhToan());
 }
}

