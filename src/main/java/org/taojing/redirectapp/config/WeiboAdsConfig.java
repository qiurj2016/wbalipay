package org.taojing.redirectapp.config;

import lombok.Data;

@Data
public class WeiboAdsConfig {
    private String clientId = "20250910710940100";
    private String redirectUri ="https://666.dgtaojing.com/wb/mapi/callback";
    private String authUrl = "https://api.biz.weibo.com/oauth/authorize";
    private String tokenUrl = "https://api.biz.weibo.com/oauth/token";
    private String refreshTokenUrl = "https://api.biz.weibo.com/oauth/refresh_token";
}