package org.taojing.redirectapp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.taojing.redirectapp.config.WeiboAdsConfig;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.AdPlan;
import org.taojing.redirectapp.vo.AdsListResponse;
import org.taojing.redirectapp.vo.EditAdRequest;
import org.taojing.redirectapp.vo.WeiboToken;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WeiboAdsClient {
    private final WeiboAdsConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private static final Logger logger = LoggerFactory.getLogger(WeiboAdsClient.class);

    @Autowired
    public WeiboAdsClient(WeiboAdsConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    // 保留原有的方法，但确保使用this.config获取配置
    public String buildAuthorizationUrl(String scope, String state) {
        try {
            return String.format("%s?client_id=%s&redirect_uri=%s&response_type=code&state=%s&scope=%s",
                    config.getAuthUrl(),
                    config.getClientId(),
                    java.net.URLEncoder.encode(config.getRedirectUri(), java.nio.charset.StandardCharsets.UTF_8.name()),
                    java.net.URLEncoder.encode(state, java.nio.charset.StandardCharsets.UTF_8.name()),
                    java.net.URLEncoder.encode(scope, java.nio.charset.StandardCharsets.UTF_8.name()));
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

    /**
     * 获取广告计划列表
     * @param accessToken 访问令牌
     * @param params 查询参数
     * @return 广告计划列表响应
     * @throws WeiboAdsException API调用异常
     */
    public AdsListResponse getAdsList(String accessToken, Map<String, Object> params) throws WeiboAdsException {
        // 构建URL
        HttpUrl.Builder urlBuilder = HttpUrl.parse("https://api.biz.weibo.com/v3/ads").newBuilder();

        // 添加查询参数
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                if (entry.getValue() != null) {
                    if (entry.getValue() instanceof List) {
                        // 处理数组参数
                        List<?> list = (List<?>) entry.getValue();
                        for (Object item : list) {
                            urlBuilder.addQueryParameter(entry.getKey(), String.valueOf(item));
                        }
                    } else {
                        urlBuilder.addQueryParameter(entry.getKey(), String.valueOf(entry.getValue()));
                    }
                }
            }
        }

        String requestUrl = urlBuilder.build().toString();
        logger.info("请求微博广告API: {}", requestUrl);

        // 创建请求
        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();

        // 执行请求
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMsg = "获取广告计划列表失败: " + response.message();
                logger.error(errorMsg);
                throw new WeiboAdsException(errorMsg);
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                String errorMsg = "响应体为空";
                logger.error(errorMsg);
                throw new WeiboAdsException(errorMsg);
            }

            String responseString = responseBody.string();

            // 记录原始响应到日志（JSON格式）
            logger.info("微博广告API响应: {}", responseString);

            // 解析响应
            AdsListResponse adsListResponse = objectMapper.readValue(responseString, AdsListResponse.class);

            // 记录解析后的响应到日志（JSON格式）
            try {
                String jsonResponse = objectMapper.writeValueAsString(adsListResponse);
                logger.info("解析后的广告计划列表响应: {}", jsonResponse);
            } catch (JsonProcessingException e) {
                logger.warn("无法将响应转换为JSON字符串: {}", e.getMessage());
            }

            return adsListResponse;
        } catch (IOException e) {
            String errorMsg = "HTTP请求异常: " + e.getMessage();
            logger.error(errorMsg, e);
            throw new WeiboAdsException(errorMsg);
        }
    }
    /**
     * 获取广告计划列表（简化版）
     * @param accessToken 访问令牌
     * @param page 页码
     * @param pageSize 每页大小
     * @return 广告计划列表响应
     * @throws WeiboAdsException API调用异常
     */
    public AdsListResponse getAdsList(String accessToken, Integer page, Integer pageSize) throws WeiboAdsException {

        Map<String,Object> map = new HashMap<>();
        map.put("page",page);
        map.put("page_size",pageSize);
        return getAdsList(accessToken, map);
    }

    /**
     * 编辑广告计划
     * @param adId 广告计划ID
     * @param accessToken 访问令牌
     * @param request 编辑请求参数
     * @return 编辑结果
     * @throws WeiboAdsException API调用异常
     */
    public Map<String, Object> editAdPlan(Long adId, String accessToken, EditAdRequest request) throws WeiboAdsException {
        String url = "https://api.biz.weibo.com/v3/ads/" + adId;

        try {
            // 将请求对象转换为JSON字符串
            String requestJson = objectMapper.writeValueAsString(request);
            logger.info("编辑广告计划请求: {}", requestJson);

            // 创建请求体
            RequestBody body = RequestBody.create(
                    requestJson,
                    MediaType.parse("application/json")
            );

            // 创建请求
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .put(body)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .addHeader("Content-Type", "application/json")
                    .build();

            // 执行请求
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    String errorMsg = "编辑广告计划失败: " + response.message();
                    logger.error(errorMsg);
                    throw new WeiboAdsException(errorMsg);
                }

                ResponseBody responseBody = response.body();
                if (responseBody == null) {
                    String errorMsg = "响应体为空";
                    logger.error(errorMsg);
                    throw new WeiboAdsException(errorMsg);
                }

                String responseString = responseBody.string();
                logger.info("编辑广告计划响应: {}", responseString);

                // 解析响应
                return objectMapper.readValue(responseString, new TypeReference<Map<String, Object>>() {});
            }
        } catch (JsonProcessingException e) {
            String errorMsg = "构建请求参数失败: " + e.getMessage();
            logger.error(errorMsg);
            throw new WeiboAdsException(errorMsg);
        } catch (IOException e) {
            String errorMsg = "HTTP请求异常: " + e.getMessage();
            logger.error(errorMsg);
            throw new WeiboAdsException(errorMsg);
        }
    }

    /**
     * 编辑广告计划（增强版）
     * @param adId 广告计划ID
     * @param accessToken 访问令牌
     * @param request 编辑请求参数
     * @return 编辑结果
     * @throws WeiboAdsException API调用异常
     */
    public Map<String, Object> editAdPlanEnhanced(Long adId, String accessToken, EditAdRequest request) throws WeiboAdsException {
        String url = "https://api.biz.weibo.com/v3/ads/" + adId;

        try {
            // 将请求对象转换为JSON字符串
            String requestJson = objectMapper.writeValueAsString(request);
            logger.info("编辑广告计划请求: URL={}, Body={}", url, requestJson);

            // 创建请求体
            RequestBody body = RequestBody.create(
                    requestJson,
                    MediaType.parse("application/json")
            );

            // 创建请求
            Request httpRequest = new Request.Builder()
                    .url(url)
                    .put(body)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .addHeader("Content-Type", "application/json")
                    .build();

            // 执行请求
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                // 记录完整的响应信息
                logger.info("响应状态码: {}", response.code());
                logger.info("响应头: {}", response.headers());

                ResponseBody responseBody = response.body();
                if (responseBody == null) {
                    String errorMsg = "响应体为空";
                    logger.error(errorMsg);
                    throw new WeiboAdsException(errorMsg);
                }

                String responseString = responseBody.string();
                logger.info("编辑广告计划响应: {}", responseString);

                // 解析响应
                Map<String, Object> result = objectMapper.readValue(responseString, new TypeReference<Map<String, Object>>() {});

                // 检查响应中是否包含错误信息
                if (result.containsKey("code") && !result.get("code").equals(0)) {
                    String errorMsg = "API返回错误: " + result.get("message");
                    logger.error(errorMsg);
                    throw new WeiboAdsException(errorMsg);
                }

                return result;
            }
        } catch (JsonProcessingException e) {
            String errorMsg = "构建请求参数失败: " + e.getMessage();
            logger.error(errorMsg);
            throw new WeiboAdsException(errorMsg);
        } catch (IOException e) {
            String errorMsg = "HTTP请求异常: " + e.getMessage();
            logger.error(errorMsg);
            throw new WeiboAdsException(errorMsg);
        }
    }

    /**
     * 获取广告计划详情
     * @param adId 广告计划ID
     * @param accessToken 访问令牌
     * @return 广告计划详情
     * @throws WeiboAdsException API调用异常
     */
    public AdPlan getAdPlanDetail(Long adId, String accessToken) throws WeiboAdsException {
        String url = "https://api.biz.weibo.com/v3/ads/" + adId;

        // 创建请求
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();

        // 执行请求
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new WeiboAdsException("获取广告计划详情失败: " + response.message());
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new WeiboAdsException("响应体为空");
            }

            String responseString = responseBody.string();
            logger.info("广告计划详情响应: {}", responseString);

            // 解析响应 - 注意API返回的是包含data字段的包装对象
            Map<String, Object> responseMap = objectMapper.readValue(responseString, new TypeReference<Map<String, Object>>() {});

            if (responseMap.containsKey("data")) {
                // 提取data字段中的广告计划信息
                Object data = responseMap.get("data");
                String dataJson = objectMapper.writeValueAsString(data);
                return objectMapper.readValue(dataJson, AdPlan.class);
            } else {
                // 如果没有data字段，直接解析整个响应
                return objectMapper.readValue(responseString, AdPlan.class);
            }
        } catch (IOException e) {
            throw new WeiboAdsException("HTTP请求异常: " + e.getMessage());
        }
    }
}
