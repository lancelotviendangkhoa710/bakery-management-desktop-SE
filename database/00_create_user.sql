-- Tạo schema BAKERY_MANAGER cho ứng dụng. Chạy MỘT LẦN, trước install.sql,
-- bằng SQL*Plus với tài khoản quản trị (SYSTEM hoặc SYS).
-- Mật khẩu được hỏi lúc chạy, không ghi vào tệp. Không dùng dấu " trong mật khẩu.
-- PDB mặc định của Oracle Free là FREEPDB1; đổi tên bên dưới nếu dùng PDB khác.

WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
SET DEFINE ON
SET VERIFY OFF

ACCEPT MATKHAU CHAR PROMPT 'Mat khau moi cho BAKERY_MANAGER: ' HIDE

ALTER SESSION SET CONTAINER = FREEPDB1;

CREATE USER BAKERY_MANAGER IDENTIFIED BY "&MATKHAU" QUOTA UNLIMITED ON USERS;

GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE SEQUENCE,
      CREATE PROCEDURE, CREATE TRIGGER, CREATE JOB TO BAKERY_MANAGER;

UNDEFINE MATKHAU
PROMPT Da tao BAKERY_MANAGER. Buoc tiep theo: chay install.sql bang tai khoan nay.
EXIT;
