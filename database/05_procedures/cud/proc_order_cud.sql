    -- Tạo đơn, thu cọc và cập nhật tồn kho trong một giao dịch SERIALIZABLE.
    -- Giữ snapshot giá và tồn kho cho tới khi giao dịch hoàn tất.
    -- Chỉ COMMIT sau khi đơn, chi tiết và phiếu thu đều thành công.

    CREATE OR REPLACE PROCEDURE PROC_TAODONHANG(
        P_NGAYGIONHANBANH IN DONDATHANG.NGAYGIONHANBANH%TYPE,
        P_MAKH          IN DONDATHANG.MAKH%TYPE DEFAULT NULL,
        P_MANV_LAP      IN DONDATHANG.MANV_LAP%TYPE,
        P_MATRANGTHAI   IN DONDATHANG.MATRANGTHAI%TYPE,
        P_TIENDACOC     IN DONDATHANG.TIENDACOC%TYPE DEFAULT 0,
        P_HINHTHUCNHAN  IN DONDATHANG.HINHTHUCNHAN%TYPE DEFAULT 1,
        P_DIACHIGIAO    IN DONDATHANG.DIACHIGIAO%TYPE DEFAULT NULL,
        P_JSONCHITIET   IN CLOB,
        P_MADON_OUT     OUT DONDATHANG.MADON%TYPE,
        P_MAPTTT        IN PHUONGTHUCTT.MAPTTT%TYPE DEFAULT NULL,
        P_MACA          IN CALAMVIEC.MACA%TYPE DEFAULT NULL,
        P_PHANTRAMGIAMGIA IN DONDATHANG.PHANTRAMGIAMGIA%TYPE DEFAULT 0
    )
        IS
        TYPE T_REC_CHITIET IS RECORD (
                                         MASP        NUMBER,
                                         SOLUONG     NUMBER,
                                         DONGIA      NUMBER,
                                         IS_CUSTOM   VARCHAR2(10),
                                         GHICHU      NVARCHAR2(200),
                                         PHUKIEN     NVARCHAR2(500),
                                         MAKC        NUMBER,
                                         MACOT       NUMBER,
                                         MANHAN      NUMBER,
                                         MATRANGTRI  NUMBER
                                     );
        TYPE T_TAB_CHITIET IS TABLE OF T_REC_CHITIET INDEX BY PLS_INTEGER;
        V_TAB       T_TAB_CHITIET;
        V_IDX       PLS_INTEGER := 0;


        TYPE T_TAB_TONKHO IS TABLE OF NUMBER INDEX BY PLS_INTEGER;
        V_TONKHO_CACHE  T_TAB_TONKHO;

        V_TONGTIEN    NUMBER := 0;
        V_TONKHO      NUMBER := 0;
        V_TENSP       NVARCHAR2(200);
        V_NGAYLAP     TIMESTAMP;
        V_NGAYNHAN    TIMESTAMP;
        V_DONHOANTHANH NUMBER := 0;
        V_COBANHTUYCHINH BOOLEAN := FALSE;
        V_TENPTTT PHUONGTHUCTT.TENPTTT%TYPE;
        V_MACA CALAMVIEC.MACA%TYPE;
        V_MALOAITHUCHI LOAITHUCHI.MALOAITHUCHI%TYPE;
    BEGIN


       EXECUTE IMMEDIATE 'ALTER SESSION SET ISOLATION_LEVEL = SERIALIZABLE';
      --EXECUTE IMMEDIATE 'ALTER SESSION SET ISOLATION_LEVEL = READ COMMITTED';

        -- 0. Validate JSON input
        IF P_JSONCHITIET IS NULL OR DBMS_LOB.GETLENGTH(P_JSONCHITIET) = 0 THEN
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_TAO_DON,
                                    'Du lieu chi tiet don hang rong. Vui long them it nhat 1 san pham vao don.');
        END IF;

        -- 1. Parse JSON vào collection
        FOR J IN (
            SELECT J.MASP, J.SOLUONG, J.DONGIA, J.IS_CUSTOM,
                   J.GHICHU, J.PHUKIEN, J.MAKC, J.MACOT, J.MANHAN, J.MATRANGTRI
            FROM JSON_TABLE(P_JSONCHITIET, '$[*]'
                            COLUMNS (
                                MASP    NUMBER PATH '$.maSP',
                                SOLUONG NUMBER PATH '$.soLuong',
                                DONGIA  NUMBER PATH '$.donGia',
                                IS_CUSTOM VARCHAR2(10) PATH '$.isCustom',
                                GHICHU  NVARCHAR2(200) PATH '$.ghiChu',
                                PHUKIEN NVARCHAR2(500) PATH '$.phuKien',
                                MAKC    NUMBER PATH '$.maKC',
                                MACOT   NUMBER PATH '$.maCot',
                                MANHAN  NUMBER PATH '$.maNhan',
                                MATRANGTRI NUMBER PATH '$.maTrangTri'
                                )
                 ) J
            ) LOOP
                V_IDX := V_IDX + 1;
                V_TAB(V_IDX).MASP := J.MASP;
                V_TAB(V_IDX).SOLUONG := J.SOLUONG;
                V_TAB(V_IDX).DONGIA := J.DONGIA;
                V_TAB(V_IDX).IS_CUSTOM := J.IS_CUSTOM;
                V_TAB(V_IDX).GHICHU := J.GHICHU;
                V_TAB(V_IDX).PHUKIEN := J.PHUKIEN;
                V_TAB(V_IDX).MAKC := J.MAKC;
                V_TAB(V_IDX).MACOT := J.MACOT;
                V_TAB(V_IDX).MANHAN := J.MANHAN;
                V_TAB(V_IDX).MATRANGTRI := J.MATRANGTRI;
                V_TONGTIEN := V_TONGTIEN + NVL(J.SOLUONG * J.DONGIA, 0);
            END LOOP;

        IF V_TAB.COUNT = 0 THEN
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_TAO_DON,
                                    'Du lieu JSON khong chua chi tiet san pham hop le.');
        END IF;

        -- ============================================================
        -- PHASE 1: Cả 2 thu ngân đều đọc cùng giá trị SOLUONGTON ở đây
        -- ============================================================


        FOR I IN 1..V_TAB.COUNT LOOP
                IF LOWER(NVL(V_TAB(I).IS_CUSTOM, 'false')) = 'false' THEN
                    SELECT SOLUONGTON, TENSP, GIABAN
                    INTO V_TONKHO, V_TENSP, V_TAB(I).DONGIA
                    FROM SANPHAM
                    WHERE MASP = V_TAB(I).MASP;
                    V_TONKHO_CACHE(I) := V_TONKHO;

                    IF V_TONKHO < V_TAB(I).SOLUONG THEN
                        IF V_TONKHO = 0 THEN
                            RAISE_APPLICATION_ERROR(
                                    PKG_ERROR_CODES.ERR_SP_HET_HANG,
                                    'San pham "' || V_TENSP || '" da het hang. Co nguoi vua mua truoc ban, vui long chon san pham khac.'
                            );
                        ELSE
                            RAISE_APPLICATION_ERROR(
                                    PKG_ERROR_CODES.ERR_SP_HET_HANG,
                                    'San pham "' || V_TENSP || '" chi con ' || V_TONKHO || ' cai, khong du ' || V_TAB(I).SOLUONG || ' cai yeu cau.'
                            );
                        END IF;
                    END IF;
                END IF;
            END LOOP;

        -- [DEMO Non-repeatable Read] Đọc lại GIABAN → GHI ĐÈ V_TAB(I).DONGIA
        -- • READ COMMITTED: đọc giá MỚI → INSERT giá mới → BUG NRR hiện trong đơn
        -- • SERIALIZABLE: đọc giá CŨ (snapshot) → INSERT giá cũ
        FOR I IN 1..V_TAB.COUNT LOOP
            IF LOWER(NVL(V_TAB(I).IS_CUSTOM, 'false')) = 'false' THEN
                SELECT GIABAN INTO V_TAB(I).DONGIA
                FROM SANPHAM
                WHERE MASP = V_TAB(I).MASP;
            END IF;
        END LOOP;




        -- 3. Insert Đơn Hàng
        V_NGAYLAP := LOCALTIMESTAMP;
        V_NGAYNHAN := P_NGAYGIONHANBANH;
        SELECT COUNT(*) INTO V_DONHOANTHANH FROM TRANGTHAIDON
        WHERE MATRANGTHAI = P_MATRANGTHAI AND TENTRANGTHAI = N'Hoàn thành';
        FOR I IN 1..V_TAB.COUNT LOOP
            IF LOWER(NVL(V_TAB(I).IS_CUSTOM, 'false')) = 'true' THEN
                V_COBANHTUYCHINH := TRUE;
            END IF;
        END LOOP;
        -- Bán tại quầy nhận ngay; dùng chung đồng hồ DB.
        IF P_HINHTHUCNHAN = 1 AND V_DONHOANTHANH = 1 AND NOT V_COBANHTUYCHINH THEN
            V_NGAYNHAN := GREATEST(P_NGAYGIONHANBANH, V_NGAYLAP);
        END IF;
        INSERT INTO DONDATHANG (NGAYLAP, NGAYGIONHANBANH, MAKH, MANV_LAP, MATRANGTHAI, TONGTIENHDBAN, TIENDACOC, HINHTHUCNHAN, DIACHIGIAO, PHANTRAMGIAMGIA)
        VALUES (V_NGAYLAP, V_NGAYNHAN, P_MAKH, P_MANV_LAP, P_MATRANGTHAI, 0, 0, P_HINHTHUCNHAN, P_DIACHIGIAO, NVL(P_PHANTRAMGIAMGIA, 0))
        RETURNING MADON INTO P_MADON_OUT;

        -- 4. Insert chi tiết 

        PKG_ERROR_CODES.G_SKIP_STOCK_TRIGGER := TRUE;
        FOR I IN 1..V_TAB.COUNT LOOP
            IF LOWER(NVL(V_TAB(I).IS_CUSTOM, 'false')) = 'false' THEN
                INSERT INTO CTDONHANG (MADON, MASP, SOLUONG, DONGIA)
                VALUES (P_MADON_OUT, V_TAB(I).MASP, V_TAB(I).SOLUONG, V_TAB(I).DONGIA);
            ELSIF LOWER(V_TAB(I).IS_CUSTOM) = 'true' THEN
                -- DONGIAVON được TRG_CTDONTUYCHINH_GIAVON tự động gán, không cần truyền
                INSERT INTO CTDONTUYCHINH (
                    MADON, MASP, SOLUONG, DONGIA,
                    LOICHUCTRENBANH, GHICHUTHOBANH,
                    MAKC, MACOT, MANHAN, MATRANGTRI,
                    THOIGIANCHUANBI
                ) VALUES (
                    P_MADON_OUT, V_TAB(I).MASP, V_TAB(I).SOLUONG, V_TAB(I).DONGIA,
                    V_TAB(I).GHICHU, V_TAB(I).PHUKIEN,
                    NULLIF(V_TAB(I).MAKC, 0), NULLIF(V_TAB(I).MACOT, 0),
                    NULLIF(V_TAB(I).MANHAN, 0), NULLIF(V_TAB(I).MATRANGTRI, 0),
                    1 
                );
                -- Bánh tùy chỉnh không có trigger cộng tổng tiền nên cộng tại đây.
                UPDATE DONDATHANG
                SET TONGTIENHDBAN = NVL(TONGTIENHDBAN, 0) + V_TAB(I).SOLUONG * V_TAB(I).DONGIA
                WHERE MADON = P_MADON_OUT;
            END IF;
        END LOOP;
        PKG_ERROR_CODES.G_SKIP_STOCK_TRIGGER := FALSE;

        FOR I IN 1..V_TAB.COUNT LOOP
            IF LOWER(NVL(V_TAB(I).IS_CUSTOM, 'false')) = 'false' THEN
                UPDATE SANPHAM
                SET SOLUONGTON = V_TONKHO_CACHE(I) - V_TAB(I).SOLUONG
                WHERE MASP = V_TAB(I).MASP;
            END IF;
        END LOOP;

        -- 4.5. Gán tiền cọc
        UPDATE DONDATHANG
        SET TIENDACOC = NVL(P_TIENDACOC, 0)
        WHERE MADON = P_MADON_OUT;

        -- 5. Ghi sổ cọc và thu tiền mặt cùng giao dịch với đơn và tồn kho.
        IF NVL(P_TIENDACOC, 0) > 0 THEN
            SELECT TENPTTT INTO V_TENPTTT
            FROM PHUONGTHUCTT
            WHERE MAPTTT = P_MAPTTT AND THOIDIEMXOA IS NULL;

            SELECT MACA INTO V_MACA FROM CALAMVIEC
            WHERE MACA = P_MACA AND THOIGIANDONGCA IS NULL FOR UPDATE;
            INSERT INTO GIAODICHCOCHOAN (MADON, MACA, MAPTTT, MANV, LOAIGD, SOTIEN)
            VALUES (P_MADON_OUT, V_MACA, P_MAPTTT, P_MANV_LAP, 'THU_COC', P_TIENDACOC);

            IF UPPER(V_TENPTTT) LIKE N'%TIỀN MẶT%'
               OR UPPER(V_TENPTTT) LIKE '%TIEN MAT%' THEN

                SELECT MIN(MALOAITHUCHI) INTO V_MALOAITHUCHI
                FROM LOAITHUCHI
                WHERE TENLOAITHUCHI = N'Thu tiền cọc'
                  AND UPPER(PHANLOAI) = 'THU' AND THOIDIEMXOA IS NULL;
                IF V_MALOAITHUCHI IS NULL THEN
                    INSERT INTO LOAITHUCHI (TENLOAITHUCHI, PHANLOAI)
                    VALUES (N'Thu tiền cọc', 'Thu')
                    RETURNING MALOAITHUCHI INTO V_MALOAITHUCHI;
                END IF;

                INSERT INTO PHIEUTHUCHI (MALOAITHUCHI, SOTIEN, MANV, MAHD, MACA, MAPTTT, GHICHU)
                VALUES (V_MALOAITHUCHI, P_TIENDACOC, P_MANV_LAP, NULL, V_MACA, P_MAPTTT,
                        N'Thu cọc đơn hàng #' || P_MADON_OUT);
            END IF;
        END IF;

        -- 6. Lịch sử & log
        INSERT INTO LICHSUDONHANG (MADON, MATRANGTHAI_CU, MATRANGTHAI_MOI, THOIGIANTHAYDOI, MANV_CAPNHAT)
        VALUES (P_MADON_OUT, NULL, P_MATRANGTHAI, CURRENT_TIMESTAMP, P_MANV_LAP);

        INSERT INTO HOATDONGNHANVIEN (MANV, NHOM, HANHDONG, ENTITY_ID)
        VALUES (P_MANV_LAP, 'DON_HANG', 'Tao don hang moi #' || P_MADON_OUT, P_MADON_OUT);

        COMMIT;

    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            -- Reset flag + isolation level
            PKG_ERROR_CODES.G_SKIP_STOCK_TRIGGER := FALSE;
            EXECUTE IMMEDIATE 'ALTER SESSION SET ISOLATION_LEVEL = READ COMMITTED';
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_TAO_DON, 'Lỗi hệ thống khi tạo đơn hàng: ' || SQLERRM);
    END;
    /
    commit ;

    -- Hủy đơn đặt trước, hoàn kho và hoàn cọc trong cùng giao dịch.
    CREATE OR REPLACE PROCEDURE PROC_HUYDON_HOANCOC (
        P_MADON     IN DONDATHANG.MADON%TYPE,
        P_LYDOHUY   IN NVARCHAR2,
        P_MANV      IN NHANVIEN.MANV%TYPE,
        P_SOTIENHOANTIEN IN NUMBER,
        P_MACA      IN CALAMVIEC.MACA%TYPE,
        P_MAPTTT    IN PHUONGTHUCTT.MAPTTT%TYPE DEFAULT NULL
    )
    IS
        V_MATRANGTHAI_HUY   NUMBER;
        V_MALOAITHUCHI_CHI  NUMBER;
        V_MATRANGTHAI_CU    DONDATHANG.MATRANGTHAI%TYPE;
        V_TENTRANGTHAI_CU   TRANGTHAIDON.TENTRANGTHAI%TYPE;
        V_TIENDACOC         DONDATHANG.TIENDACOC%TYPE;
        V_TONGPHANBO NUMBER;
        V_MACA             CALAMVIEC.MACA%TYPE;
        V_TENPTTT_HOAN     PHUONGTHUCTT.TENPTTT%TYPE;
    BEGIN
        -- Khóa đơn để không hoàn kho và tiền cọc hai lần khi hủy đồng thời.
        SELECT MATRANGTHAI, NVL(TIENDACOC, 0)
        INTO V_MATRANGTHAI_CU, V_TIENDACOC
        FROM DONDATHANG WHERE MADON = P_MADON FOR UPDATE;

        SELECT UPPER(TENTRANGTHAI) INTO V_TENTRANGTHAI_CU
        FROM TRANGTHAIDON WHERE MATRANGTHAI = V_MATRANGTHAI_CU;
        IF V_TENTRANGTHAI_CU IN (N'HỦY', 'HUY', N'ĐÃ HỦY', 'DA HUY', N'HOÀN THÀNH', 'HOAN THANH') THEN
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_DON, N'Trạng thái đơn không cho phép hủy.');
        END IF;
        IF NVL(P_SOTIENHOANTIEN, 0) < 0 OR NVL(P_SOTIENHOANTIEN, 0) > V_TIENDACOC THEN
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_DON, N'Tiền hoàn phải từ 0 đến số tiền đã cọc.');
        END IF;
        IF NVL(P_SOTIENHOANTIEN, 0) > 0 THEN
            SELECT UPPER(TENPTTT) INTO V_TENPTTT_HOAN
            FROM PHUONGTHUCTT WHERE MAPTTT = P_MAPTTT AND THOIDIEMXOA IS NULL;
            IF V_TENPTTT_HOAN NOT IN (N'TIỀN MẶT', 'TIEN MAT', N'CHUYỂN KHOẢN', 'CHUYEN KHOAN') THEN
                RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_DON, N'Phương thức hoàn tiền không hợp lệ.');
            END IF;
            SELECT MACA INTO V_MACA FROM CALAMVIEC
            WHERE MACA = P_MACA AND THOIGIANDONGCA IS NULL FOR UPDATE;
        END IF;

        -- 1. Lấy mã trạng thái "Đã hủy"
        SELECT MATRANGTHAI INTO V_MATRANGTHAI_HUY
        FROM TRANGTHAIDON
        WHERE UPPER(TENTRANGTHAI) IN (N'HỦY', 'HUY', N'ĐÃ HỦY', 'DA HUY')
          AND ROWNUM = 1;

        -- 2. Cập nhật trạng thái đơn sang "Đã hủy"
        UPDATE DONDATHANG
        SET MATRANGTHAI = V_MATRANGTHAI_HUY
        WHERE MADON = P_MADON;

        IF SQL%ROWCOUNT = 0 THEN
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_DON, N'Không tìm thấy đơn hàng để hủy: ' || P_MADON);
        END IF;

        -- 3. Hoàn bánh bán sẵn đã trừ lúc tạo chi tiết đơn.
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

        -- 4. Ghi lịch sử hủy
        INSERT INTO LICHSUDONHANG (MADON, MATRANGTHAI_CU, MATRANGTHAI_MOI, THOIGIANTHAYDOI, MANV_CAPNHAT, GHICHU)
        VALUES (P_MADON, V_MATRANGTHAI_CU, V_MATRANGTHAI_HUY, CURRENT_TIMESTAMP, P_MANV, SUBSTR(P_LYDOHUY, 1, 100));

        -- 5. Ghi log hoạt động nhân viên
        INSERT INTO HOATDONGNHANVIEN (MANV, NHOM, HANHDONG, ENTITY_ID)
        VALUES (P_MANV, 'DON_HANG', N'Huy don hang #' || P_MADON || N' — ' || P_LYDOHUY, P_MADON);

        -- 6. Nếu có hoàn tiền → tạo phiếu chi trong CÙNG transaction
        IF NVL(P_SOTIENHOANTIEN, 0) > 0 THEN
            -- Lấy mã loại chi "Hoàn tiền" (động, không hardcode ID)
            BEGIN
                SELECT MALOAITHUCHI INTO V_MALOAITHUCHI_CHI
                FROM LOAITHUCHI
                WHERE (UPPER(TENLOAITHUCHI) LIKE N'%HOAN%TIEN%'
                       OR UPPER(TENLOAITHUCHI) LIKE N'%HOÀN%TIỀN%')
                  AND PHANLOAI = 'Chi'
                  AND THOIDIEMXOA IS NULL
                  AND ROWNUM = 1;
            EXCEPTION
                WHEN NO_DATA_FOUND THEN
                    -- Tự tạo loại chi "Hoàn tiền" nếu chưa có
                    INSERT INTO LOAITHUCHI (TENLOAITHUCHI, PHANLOAI, THOIDIEMXOA, MANX)
                    VALUES (N'Hoàn tiền', 'Chi', NULL, NULL)
                    RETURNING MALOAITHUCHI INTO V_MALOAITHUCHI_CHI;
            END;

            INSERT INTO GIAODICHCOCHOAN (MADON, MACA, MAPTTT, MANV, LOAIGD, SOTIEN)
            VALUES (P_MADON, V_MACA, P_MAPTTT, P_MANV, 'HOAN_COC', P_SOTIENHOANTIEN);

            -- Tạo phiếu chi hoàn tiền — liên kết với đơn hàng
            INSERT INTO PHIEUTHUCHI (MALOAITHUCHI, SOTIEN, MANV, MAHD, MAPN, MACA, MAPTTT, GHICHU)
            VALUES (
                V_MALOAITHUCHI_CHI,
                P_SOTIENHOANTIEN,
                P_MANV,
                NULL,                  -- MAHD: không có hóa đơn
                NULL,                  -- MAPN: không phải phiếu nhập kho
                V_MACA,                -- Ca hiện tại đã khóa và kiểm tra còn mở
                P_MAPTTT,
                N'Hoàn tiền cọc đơn hàng #' || P_MADON
            );
        END IF;

        COMMIT;

    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_DON, N'Lỗi hệ thống khi hủy đơn hàng: ' || SQLERRM);
    END;
    /
