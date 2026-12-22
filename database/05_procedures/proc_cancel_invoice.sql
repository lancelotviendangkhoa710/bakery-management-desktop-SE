

-- Hủy hóa đơn bán lẻ trong ca đang mở và hoàn kho trong cùng giao dịch.
CREATE OR REPLACE PROCEDURE PROC_HUYHOADONBANLE(
    P_MADON         IN DONDATHANG.MADON%TYPE,
    P_LYDOHUY       IN NVARCHAR2,
    P_MANV_CAPNHAT  IN NHANVIEN.MANV%TYPE
)
IS
    V_MATRANGTHAI_CU NUMBER;
    V_MATT_HUY       NUMBER;
    V_TENTRANGTHAI   TRANGTHAIDON.TENTRANGTHAI%TYPE;
    V_MACA          CALAMVIEC.MACA%TYPE;
    V_HINHTHUCNHAN   NUMBER;
    V_TONGPHANBO NUMBER;
BEGIN
    -- 1. Lấy trạng thái hiện tại và hình thức nhận (Lock dòng đơn — ngăn 2 NV cùng hủy 1 đơn)
    SELECT MATRANGTHAI, HINHTHUCNHAN
    INTO V_MATRANGTHAI_CU, V_HINHTHUCNHAN
    FROM DONDATHANG
    WHERE MADON = P_MADON
    FOR UPDATE;

    -- 2. Chỉ cho phép hủy đơn bán trực tiếp (HINHTHUCNHAN = 1)
    IF NVL(V_HINHTHUCNHAN, 0) != 1 THEN
        RAISE_APPLICATION_ERROR(
            PKG_ERROR_CODES.ERR_TRANG_THAI_KHONG_HOP_LE,
            N'Chỉ được hủy hóa đơn bán lẻ. Đơn đặt trước sử dụng chức năng hủy đơn.'
        );
    END IF;

    -- 3. Kiểm tra trạng thái hiện tại có phải Hoàn thành không
    SELECT UPPER(TENTRANGTHAI) INTO V_TENTRANGTHAI
    FROM TRANGTHAIDON WHERE MATRANGTHAI = V_MATRANGTHAI_CU;

    IF V_TENTRANGTHAI NOT IN ('HOAN THANH', N'HOÀN THÀNH') THEN
        RAISE_APPLICATION_ERROR(
            PKG_ERROR_CODES.ERR_TRANG_THAI_KHONG_HOP_LE,
            N'Hóa đơn không ở trạng thái hoàn thành, không thể hủy.'
        );
    END IF;

    -- Chỉ hủy hóa đơn của ca còn mở; khóa ca để không đóng ca đồng thời.
    SELECT MACA INTO V_MACA FROM HOADON
    WHERE MADON = P_MADON AND NVL(TRANGTHAI, 'active') <> 'cancelled'
    FOR UPDATE;
    SELECT MACA INTO V_MACA FROM CALAMVIEC
    WHERE MACA = V_MACA AND THOIGIANDONGCA IS NULL FOR UPDATE;

    -- 4. Lấy ID trạng thái Hủy
    SELECT MATRANGTHAI INTO V_MATT_HUY
    FROM TRANGTHAIDON
    WHERE UPPER(TENTRANGTHAI) IN ('HUY', N'HỦY')
    FETCH FIRST 1 ROW ONLY;

    -- 5. Cập nhật trạng thái đơn → Hủy
    UPDATE DONDATHANG
    SET MATRANGTHAI = V_MATT_HUY
    WHERE MADON = P_MADON;

    -- 6. Hoàn kho theo từng sản phẩm trong chi tiết đơn

    FOR ROW_CT IN (SELECT MACTHD, MASP, SOLUONG FROM CTDONHANG WHERE MADON = P_MADON) LOOP
        SELECT NVL(SUM(PB.SOLUONG), 0) INTO V_TONGPHANBO
        FROM PHANBOME_DONHANG PB JOIN MESANXUAT M ON M.MAME = PB.MAME
        WHERE PB.MACTHD = ROW_CT.MACTHD AND M.MASP = ROW_CT.MASP;
        IF V_TONGPHANBO <> ROW_CT.SOLUONG OR V_TONGPHANBO <= 0 THEN
            RAISE_APPLICATION_ERROR(-20102,
                N'Đơn chưa có phân bổ mẻ đầy đủ. Cần đối chiếu kho thủ công trước khi hủy.');
        END IF;
        FOR ROW_PHANBO IN (
            SELECT M.MAME, M.HANSUDUNG, PB.SOLUONG
            FROM PHANBOME_DONHANG PB JOIN MESANXUAT M ON M.MAME = PB.MAME
            WHERE PB.MACTHD = ROW_CT.MACTHD AND M.MASP = ROW_CT.MASP
            ORDER BY M.MAME
            FOR UPDATE OF M.SOLUONGCONLAI
        ) LOOP
            IF ROW_PHANBO.HANSUDUNG IS NOT NULL
               AND TRUNC(ROW_PHANBO.HANSUDUNG) < TRUNC(SYSDATE) THEN
                RAISE_APPLICATION_ERROR(-20103,
                    N'Mẻ bánh của đơn đã hết hạn. Cần đối chiếu kho thủ công trước khi hủy.');
            END IF;
            UPDATE MESANXUAT
            SET SOLUONGCONLAI = NVL(SOLUONGCONLAI, 0) + ROW_PHANBO.SOLUONG
            WHERE MAME = ROW_PHANBO.MAME;
        END LOOP;
        UPDATE SANPHAM
        SET SOLUONGTON = NVL(SOLUONGTON, 0) + ROW_CT.SOLUONG
        WHERE MASP = ROW_CT.MASP;
    END LOOP;

    -- 7. Hủy chứng từ thu và hóa đơn để báo cáo, đối soát loại trừ giao dịch.
    UPDATE PHIEUTHUCHI SET TRANGTHAI = 'cancelled'
    WHERE MAHD IN (SELECT MAHD FROM HOADON WHERE MADON = P_MADON);
    UPDATE HOADON SET TRANGTHAI = 'cancelled' WHERE MADON = P_MADON;

    -- 8. Ghi nhật ký lịch sử
    INSERT INTO LICHSUDONHANG(MADON, MATRANGTHAI_CU, MATRANGTHAI_MOI, THOIGIANTHAYDOI, MANV_CAPNHAT, GHICHU)
    VALUES (P_MADON, V_MATRANGTHAI_CU, V_MATT_HUY, CURRENT_TIMESTAMP, P_MANV_CAPNHAT,
            SUBSTR(N'[HỦY HĐ BÁN LẺ] ' || P_LYDOHUY, 1, 100));

    COMMIT;

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE_APPLICATION_ERROR(-20101, N'Lỗi hủy hóa đơn bán lẻ (ca phải đang mở): ' || SQLERRM);
END;
/
