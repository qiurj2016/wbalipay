package org.taojing.redirectapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.taojing.redirectapp.config.WeiboAdsConfig;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.WeiboToken;

import java.util.Map;

public class WeiboAdsExample {

    @Autowired
    private WeiboAdsClient weiboAdsClient;

    public static void main(String[] args) {
//        weiboAdsClient.getAccessToken("c720e344a6c869e5d2bf699e5242e18b");




        // 1. 初始化配置
//        WeiboAdsConfig config = new WeiboAdsConfig();
//        config.setClientId("20250910710940100");
//        config.setRedirectUri("https://666.dgtaojing.com/wb/mapi/callback");
//
//        // 2. 创建客户端
//        WeiboAdsClient client = new WeiboAdsClient(config);
//
//        try {
//            // 3. 构建授权URL并引导用户访问
//            String authUrl = client.buildAuthorizationUrl("ads_read,ads_management,ads_insight", "custom_state_param");
//            System.out.println("请访问以下URL进行授权: " + authUrl);
//
//            // 4. 假设用户授权后返回了code，使用code获取Token
//            String code = "从回调URL获取的code";
//            WeiboToken token = client.getAccessToken(code);
//            System.out.println("获取Token成功: " + token.getAccessToken());
//
//            // 5. 使用Token创建API请求头
//            Map<String, String> headers = client.createAuthHeader(token);
//
//            // 6. 当Token即将过期时刷新
//            if (token.isAccessTokenExpiring()) {
//                System.out.println("Access Token即将过期，正在刷新...");
//                token = client.refreshToken(token.getRefreshToken());
//                System.out.println("Token刷新成功: " + token.getAccessToken());
//            }
//
//        } catch (WeiboAdsException e) {
//            System.err.println("Weibo API错误: " + e.getMessage());
//            if (e.getTraceId() != null) {
//                System.err.println("追踪ID: " + e.getTraceId());
//            }
//        }
    }
}
