package com.bakery.utils;

/** Mức thuế áp dụng cho toàn hệ thống. */
public final class ThueConstants {

    /** Thuế VAT theo tỷ lệ 0-1 (0.085 = 8,5%). Đổi cùng ràng buộc CK_DON_THANHTOAN trong database. */
    public static final double THUE_VAT = 0.085;

    private ThueConstants() {
    }
}
