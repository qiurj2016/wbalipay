package org.taojing.redirectapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.taojing.redirectapp.config.WeiboAdsConfig;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.WeiboToken;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class WeiboAdsClient {
    private final WeiboAdsConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public WeiboAdsClient(WeiboAdsConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 构建授权URL
     * @param scope 权限范围，如 "ads_read,ads_management,ads_insight"
     * @param state 自定义参数，用于防止CSRF攻击
     * @return 完整的授权URL
     */
    public String buildAuthorizationUrl(String scope, String state) {
        try {
            return String.format("%s?client_id=%s&redirect_uri=%s&response_type=code&state=%s&scope=%s",
                    config.getAuthUrl(),
                    config.getClientId(),
                    URLEncoder.encode(config.getRedirectUri(), StandardCharsets.UTF_8.name()),
                    URLEncoder.encode(state, StandardCharsets.UTF_8.name()),
                    URLEncoder.encode(scope, StandardCharsets.UTF_8.name()));
        } catch (Exception e) {
            throw new RuntimeException("构建授权URL失败", e);
        }
    }

    /**
     * 使用授权码获取Access Token
     * @param code 用户授权后返回的code
     * @return WeiboToken对象
     * @throws WeiboAdsException API调用异常
     */
    public WeiboToken getAccessToken(String code) throws WeiboAdsException {
        HttpUrl url = HttpUrl.parse(config.getTokenUrl()).newBuilder()
                .addQueryParameter("client_id", config.getClientId())
                .addQueryParameter("grant_type", "authorization_code")
                .addQueryParameter("code", code)
                .build();

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        return executeTokenRequest(request);
    }

    /**
     * 刷新Access Token
     * @param refreshToken 刷新令牌
     * @return 新的WeiboToken对象
     * @throws WeiboAdsException API调用异常
     */
    public WeiboToken refreshToken(String refreshToken) throws WeiboAdsException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("client_id", config.getClientId());
        requestBody.put("refresh_token", refreshToken);

        RequestBody body;
        try {
            body = RequestBody.create(
                    objectMapper.writeValueAsString(requestBody),
                    MediaType.parse("application/json")
            );
        } catch (Exception e) {
            throw new WeiboAdsException("构建刷新Token请求体失败");
        }

        Request request = new Request.Builder()
                .url(config.getRefreshTokenUrl())
                .post(body)
                .header("Content-Type", "application/json")
                .build();

        return executeTokenRequest(request);
    }

    /**
     * 执行Token请求并处理响应
     */
    private WeiboToken executeTokenRequest(Request request) throws WeiboAdsException {
        try (Response response = httpClient.newCall(request).execute()) {
            // 获取trace_id用于错误排查
            String traceId = response.header("X-OPEN-TRACEID");

            if (!response.isSuccessful()) {
                throw new WeiboAdsException("Token请求失败: " + response.message(), traceId);
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new WeiboAdsException("响应体为空", traceId);
            }

            String responseString = responseBody.string();

            // 处理刷新Token接口的特殊响应格式
            if (request.url().toString().equals(config.getRefreshTokenUrl())) {
                Map<String, Object> responseMap = objectMapper.readValue(responseString, Map.class);

                Integer code = (Integer) responseMap.get("code");
                if (code != null && code != 0) {
                    String msg = (String) responseMap.get("msg");
                    throw new WeiboAdsException("刷新Token失败: " + msg, code, traceId);
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                if (data == null) {
                    throw new WeiboAdsException("刷新Token响应数据为空", traceId);
                }

                return parseTokenData(data);
            } else {
                // 普通Token获取响应
                Map<String, Object> responseMap = objectMapper.readValue(responseString, Map.class);
                return parseTokenData(responseMap);
            }
        } catch (IOException e) {
            throw new WeiboAdsException("HTTP请求异常: " + e.getMessage());
        }
    }

    /**
     * 解析Token响应数据
     */
    private WeiboToken parseTokenData(Map<String, Object> data) {
        WeiboToken token = new WeiboToken();
        token.setAccessToken((String) data.get("access_token"));
        token.setExpiresIn(((Number) data.get("expires_in")).longValue());
        token.setRefreshToken((String) data.get("refresh_token"));
        token.setRefreshExpiresIn(((Number) data.get("refresh_expires_in")).longValue());
        token.setTokenType((String) data.get("token_type"));
        return token;
    }

    /**
     * 创建API请求的认证Header
     * @param token Access Token
     * @return 认证Header map
     */
    public Map<String, String> createAuthHeader(WeiboToken token) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token.getAccessToken());
        return headers;
    }
}
