WHENEVER SQLERROR EXIT SQL.SQLCODE
SET DEFINE OFF
DECLARE
    V_COUNT NUMBER;
BEGIN
    SELECT COUNT(*) INTO V_COUNT FROM ALL_TAB_COLUMNS WHERE OWNER = SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AND TABLE_NAME = 'DONDATHANG' AND COLUMN_NAME = 'PHANTRAMGIAMGIA';
    IF V_COUNT = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE DONDATHANG ADD PHANTRAMGIAMGIA NUMBER(5,2) DEFAULT 0 NOT NULL';
    END IF;
    SELECT COUNT(*) INTO V_COUNT FROM ALL_CONSTRAINTS WHERE OWNER = SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AND CONSTRAINT_NAME = 'CK_DON_GIAMGIA';
    IF V_COUNT = 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE DONDATHANG ADD CONSTRAINT CK_DON_GIAMGIA CHECK (PHANTRAMGIAMGIA BETWEEN 0 AND 100)';
    END IF;
    SELECT COUNT(*) INTO V_COUNT FROM ALL_CONSTRAINTS WHERE OWNER = SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AND CONSTRAINT_NAME = 'CK_DON_THANHTOAN';
    IF V_COUNT > 0 THEN
        EXECUTE IMMEDIATE 'ALTER TABLE DONDATHANG DROP CONSTRAINT CK_DON_THANHTOAN';
    END IF;
    EXECUTE IMMEDIATE 'ALTER TABLE DONDATHANG ADD CONSTRAINT CK_DON_THANHTOAN CHECK (TIENDACOC <= ROUND(TONGTIENHDBAN * 1.085 * (1 - PHANTRAMGIAMGIA / 100), 0))';
END;
/
-- View phục vụ màn hình Theo dõi đơn hàng (POS Tracking)
CREATE OR REPLACE VIEW VW_DanhSachDonHang AS
SELECT
    DDH.MADON,
    DDH.MAKH,
    KH.HOTEN AS TENKHACHHANG,
    DDH.MATRANGTHAI,
    TT.TENTRANGTHAI,
    DDH.NGAYGIONHANBANH,
    DDH.TONGTIENHDBAN,
    DDH.TIENDACOC,
    DDH.PHANTRAMGIAMGIA,
    DDH.HINHTHUCNHAN,
    DDH.DIACHIGIAO
FROM DONDATHANG DDH
         JOIN TRANGTHAIDON TT ON TT.MATRANGTHAI = DDH.MATRANGTHAI
         LEFT JOIN KHACHHANG KH ON KH.MAKH = DDH.MAKH;

    -- Procedure tạo đơn hàng (Two-Phase SERIALIZABLE)
    -- Phase 1: Snapshot giá + tồn kho → cache → COMMIT
    -- Phase 2: Ghi đơn + tự trừ kho bằng snapshot (Lost Update demo)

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
            COMMIT;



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

        -- 5. Lịch sử & log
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
            RAISE_APPLICATION_ERROR(PKG_ERROR_CODES.ERR_HUY_TAO_DON, 'Loi he thong khi Tao Don Hang: ' || SQLERRM);
    END;
    /

DECLARE
    V_INVALID NUMBER;
BEGIN
    SELECT COUNT(*) INTO V_INVALID FROM ALL_OBJECTS
    WHERE OWNER = SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') AND OBJECT_NAME IN ('PROC_TAODONHANG', 'VW_DANHSACHDONHANG') AND STATUS = 'VALID';
    IF V_INVALID <> 2 THEN
        RAISE_APPLICATION_ERROR(-20990, 'Khong the bien dich cac doi tuong tao don hang.');
    END IF;
END;
/
