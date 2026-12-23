import com.bakery.services.banhang.QuanLyDonHangService;
import com.bakery.model.dto.banhang.*;
import java.time.LocalDateTime;
import java.util.List;
public class OracleCheckoutSmoke {
 public static void main(String[] args) throws Exception {
  QuanLyDonHangService service=new QuanLyDonHangService();
  for (double discount : new double[]{0, 0.1}) {
   YeuCauTaoDonHangDTO req=new YeuCauTaoDonHangDTO();
   req.setMaNVLap(1); req.setMaTrangThai(2); req.setHinhThucNhan(2);
   req.setNgayGioNhanBanh(LocalDateTime.now().plusDays(2)); req.setDiaChiGiao("Dia chi kiem thu");
   req.setPhanTramGiamGia(discount); req.setTienDaCoc(Math.round(29295*(1-discount)));
   req.setItems(List.of(new YeuCauChiTietDonHangDTO(21,1,27000,false,"","")));
   int id=service.taoDonHang(req); DonDatHangDTO saved=service.layTomTatDonHang(id);
   if(saved==null || saved.getTienDaCoc().doubleValue()!=req.getTienDaCoc() || saved.getPhanTramGiamGia()!=discount*100)
    throw new AssertionError("Don sai "+id);
   System.out.println("PASS Java to Oracle preorder "+id+" discount="+discount);
  }
 }
}

