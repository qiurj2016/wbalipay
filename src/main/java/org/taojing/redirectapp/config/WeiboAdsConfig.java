package org.taojing.redirectapp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "weibo.ads")
public class WeiboAdsConfig {
    private String clientId;
    private String redirectUri;
    private String authUrl = "https://api.biz.weibo.com/oauth/authorize";
    private String tokenUrl = "https://api.biz.weibo.com/oauth/token";
    private String refreshTokenUrl = "https://api.biz.weibo.com/oauth/refresh_token";
}