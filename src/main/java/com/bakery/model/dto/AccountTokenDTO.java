package com.bakery.model.dto;

import java.time.LocalDateTime;

/** DTO ánh xạ bảng ACCOUNT_TOKEN. */
public class AccountTokenDTO extends BaseDTO {
    private long tokenId;
    private int maTaiKhoan;
    private String tokenValue;
    private LocalDateTime expiresAt;
    private LocalDateTime issuedAt;
    private String isRevoked; // 'Y' hoặc 'N'

    public AccountTokenDTO() {}

    public AccountTokenDTO(int maTaiKhoan, String tokenValue, LocalDateTime expiresAt) {
        this.maTaiKhoan = maTaiKhoan;
        this.tokenValue = tokenValue;
        this.expiresAt = expiresAt;
        this.isRevoked = "N";
    }

    public long getTokenId() { return tokenId; }
    public void setTokenId(long tokenId) { this.tokenId = tokenId; }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public void setMaTaiKhoan(int maTaiKhoan) { this.maTaiKhoan = maTaiKhoan; }

    public String getTokenValue() { return tokenValue; }
    public void setTokenValue(String tokenValue) { this.tokenValue = tokenValue; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }

    public String getIsRevoked() { return isRevoked; }
    public void setIsRevoked(String isRevoked) { this.isRevoked = isRevoked; }

    /** Kiện tra token còn hiệu lực không. */
    public boolean conHieuLuc() {
        return "N".equals(isRevoked)
                && expiresAt != null
                && !LocalDateTime.now().isAfter(expiresAt);
    }
}
