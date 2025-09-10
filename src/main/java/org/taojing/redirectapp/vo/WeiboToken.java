package org.taojing.redirectapp.vo;

import lombok.Data;

@Data
public class WeiboToken {
    private String accessToken;
    private Long expiresIn; // 剩余有效时间(秒)
    private String refreshToken;
    private Long refreshExpiresIn; // refresh_token剩余有效时间(秒)
    private String tokenType; // 通常是"Bearer"
    private Long createTime; // token创建时间(时间戳)

    public WeiboToken() {
        this.createTime = System.currentTimeMillis();
    }

    /**
     * 检查access_token是否即将过期
     */
    public boolean isAccessTokenExpiring() {
        long elapsedTime = (System.currentTimeMillis() - createTime) / 1000;
        return elapsedTime > (expiresIn - 300); // 提前5分钟认为即将过期
    }

    /**
     * 检查refresh_token是否即将过期
     */
    public boolean isRefreshTokenExpiring() {
        long elapsedTime = (System.currentTimeMillis() - createTime) / 1000;
        return elapsedTime > (refreshExpiresIn - 86400); // 提前1天认为即将过期
    }
}