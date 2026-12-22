-- Chạy một lần trên CSDL đã có; không tạo dữ liệu phân bổ giả cho đơn lịch sử.
SET DEFINE OFF
SET SQLBLANKLINES ON
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
@@../01_tables/06_batch_allocation.sql
@@../init_order_segments.sql
@@../03_functions/func_idealcash.sql
@@../03_functions/func_profit_paymethod.sql
@@../03_functions/func_profitgross.sql
@@../04_triggers/04_trg_order/trg_sync_batch_qty.sql
@@../05_procedures/proc_cancel_invoice.sql
@@../05_procedures/cud/proc_order_cud.sql

DECLARE
    V_SOLOI NUMBER;
BEGIN
    SELECT COUNT(*) INTO V_SOLOI FROM USER_ERRORS
    WHERE NAME IN ('FUNC_TINHTIENMATLYTUONG', 'FUNC_DOANHTHUTHEOPTTT',
                   'FUNC_LOINHUANGOP', 'TRG_DONGBO_SOLUONG_MESANXUAT',
                   'PROC_HUYHOADONBANLE', 'PROC_TAODONHANG', 'PROC_HUYDON_HOANCOC')
      AND ATTRIBUTE = 'ERROR';
    IF V_SOLOI > 0 THEN
        RAISE_APPLICATION_ERROR(-20104,
            N'Nâng cấp chưa hoàn tất: có đối tượng biên dịch lỗi. Kiểm tra USER_ERRORS.');
    END IF;
END;
/
