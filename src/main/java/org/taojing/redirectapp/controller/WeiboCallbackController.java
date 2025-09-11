package org.taojing.redirectapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.taojing.redirectapp.WeiboAdsClient;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wb")
public class WeiboCallbackController {
    private static final Logger logger = LoggerFactory.getLogger(WeiboCallbackController.class);

//    private final WeiboCallbackService callbackService;

//    public WeiboCallbackController(WeiboCallbackService callbackService) {
//        this.callbackService = callbackService;
//    }
    /**
     * https://api.biz.weibo.com/oauth/authorize?client_id=20250910710940100&redirect_uri=https%3A%2F%2F666.dgtaojing.com%2Fwb%2Fmapi%2Fcallback&response_type=code&state=custom_state_param&scope=ads_read%2Cads_management%2Cads_insight

     * http://666.dgtaojing.com/wb/mapi/callback
     * http://666.dgtaojing.com/wb/mapi/token?code=cfa4ae2751885246967cf5dcb0129bf2
     * {"accessToken":"ad556d09ad5cbc0e896731381fc7536e","expiresIn":86400,"refreshToken":"ra5034536b24b262c9f70a76275d290c","refreshExpiresIn":7776000,"tokenType":"Bearer","createTime":1757565265161,"accessTokenExpiring":false,"refreshTokenExpiring":false}
     * http://666.dgtaojing.com/wb/ads/simple-list?token=a66b82c01733e4ba11a13d6a0f56ffc9
     * http://666.dgtaojing.com/wb/ads/test-universe-url?token=a66b82c01733e4ba11a13d6a0f56ffc9&adId=123&universeUrl
     * http://666.dgtaojing.com/wb/ads
     * http://666.dgtaojing.com/wb/ads
     */

    @Autowired(required=true)
    private WeiboAdsClient weiboAdsClient;

    private final ObjectMapper objectMapper;

    public WeiboCallbackController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 测试修改 universe_url
     * @param token 访问令牌
     * @param adId 广告计划ID
     * @param universeUrl 新的 universe_url
     * @return 测试结果
     */
    @GetMapping("/ads/test-universe-url")
    public Object testUpdateUniverseUrl(
            @RequestParam String token,
            @RequestParam Long adId,
            @RequestParam String universeUrl,
            @RequestParam String directUrl,
            @RequestParam String name) {

        try {
            // 创建编辑请求
            EditAdRequest request = new EditAdRequest();

            // 创建标的对象
            Subject subject = new Subject();
            subject.setUniverseUrl(universeUrl);
            subject.setDirectUrl(directUrl);
            subject.setName(name);
            request.setSubject(subject);

            // 调用API编辑广告计划
            Map<String, Object> response = weiboAdsClient.editAdPlan(adId, token, request);

            Map<String,Object> map = new HashMap<>();
            map.put("success",true);
            map.put("message","universe_url 修改成功");
            map.put("data",response);
            return map;
        } catch (WeiboAdsException e) {
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message","universe_url 修改失败: " + e.getMessage());
            return map;
        }
    }

    /**
     * 编辑广告计划
     * @param adId 广告计划ID
     * @param token 访问令牌
     * @param request 编辑请求
     * @return 编辑结果
     */
    @PutMapping("/ads/{adId}")
    public Object editAdPlan(
            @PathVariable Long adId,
            @RequestParam String token,
            @RequestBody EditAdRequest request) {

        try {
            // 记录请求参数
            String requestJson = objectMapper.writeValueAsString(request);
            logger.info("收到编辑广告计划请求，adId: {}, 参数: {}", adId, requestJson);

            // 调用API编辑广告计划
            Map<String, Object> response = weiboAdsClient.editAdPlan(adId, token, request);

            // 记录成功响应
            String responseJson = objectMapper.writeValueAsString(response);
            logger.info("编辑广告计划成功: {}", responseJson);
            Map<String,Object> map = new HashMap<>();
            map.put("success",true);
            map.put("data",response);
            return map;
        } catch (WeiboAdsException e) {
            // 记录错误响应
            Map<String,Object> errorResponse = new HashMap<>();
            errorResponse.put("success",false);
            errorResponse.put("message",e.getMessage());

            try {
                String errorJson = objectMapper.writeValueAsString(errorResponse);
                logger.error("编辑广告计划失败: {}", errorJson);
            } catch (JsonProcessingException ex) {
                logger.error("编辑广告计划失败，且无法转换为JSON: {}", e.getMessage());
            }

            return errorResponse;
        } catch (JsonProcessingException e) {
            Map<String,Object> errorResponse = new HashMap<>();
            errorResponse.put("success",false);
            errorResponse.put("message","处理请求参数失败: " + e.getMessage());

            logger.error("处理请求参数失败: {}", e.getMessage());
            return errorResponse;
        }
    }

    /**
     * 专门用于修改 universe_url 的接口
     * @param adId 广告计划ID
     * @param token 访问令牌
     * @param universeUrl 新的 universe_url
     * @return 编辑结果
     */
    @PutMapping("/ads/{adId}/universe-url")
    public Object updateUniverseUrl(
            @PathVariable Long adId,
            @RequestParam String token,
            @RequestParam String universeUrl,
            @RequestParam String directUrl) {

        try {
            logger.info("收到修改 universe_url 请求，adId: {}, universeUrl: {}", adId, universeUrl);

            // 创建编辑请求
            EditAdRequest request = new EditAdRequest();

            // 创建标的对象
            Subject subject = new Subject();
            subject.setUniverseUrl(universeUrl);
            subject.setDirectUrl(directUrl);
            request.setSubject(subject);

            // 调用API编辑广告计划
            Map<String, Object> response = weiboAdsClient.editAdPlan(adId, token, request);

            // 记录成功响应
            String responseJson = objectMapper.writeValueAsString(response);
            logger.info("修改 universe_url 成功: {}", responseJson);

            Map<String,Object> map = new HashMap<>();
            map.put("success",true);
            map.put("data",response);

            return map;
        } catch (Exception e) {
            // 记录错误响应
            Map<String,Object> errorResponse = new HashMap<>();
            errorResponse.put("success",false);
            errorResponse.put("message",e.getMessage());

            try {
                String errorJson = objectMapper.writeValueAsString(errorResponse);
                logger.error("修改 universe_url 失败: {}", errorJson);
            } catch (JsonProcessingException ex) {
                logger.error("修改 universe_url 失败，且无法转换为JSON: {}", e.getMessage());
            }

            return errorResponse;
        }
    }

    /**
     * 获取广告计划列表
     */
    @GetMapping("/ads/list")
    public Object getAdsList(
            @RequestParam String token,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) Long advertiserId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<Integer> effectiveStatus,
            @RequestParam(required = false) List<Integer> objectives,
            @RequestParam(required = false) List<Long> ids,
            @RequestParam(required = false) List<Integer> billingType,
            @RequestParam(required = false) Integer isRecycled,
            @RequestParam(required = false) Long campaignId,
            @RequestParam(required = false) String adStartTime,
            @RequestParam(required = false) String adEndTime) {

        // 记录请求参数
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("token", "***"); // 不记录完整的token
        requestParams.put("page", page);
        requestParams.put("pageSize", pageSize);
        requestParams.put("advertiserId", advertiserId);
        requestParams.put("name", name);
        requestParams.put("effectiveStatus", effectiveStatus);
        requestParams.put("objectives", objectives);
        requestParams.put("ids", ids);
        requestParams.put("billingType", billingType);
        requestParams.put("isRecycled", isRecycled);
        requestParams.put("campaignId", campaignId);
        requestParams.put("adStartTime", adStartTime);
        requestParams.put("adEndTime", adEndTime);

        try {
            String paramsJson = objectMapper.writeValueAsString(requestParams);
            logger.info("收到获取广告计划列表请求，参数: {}", paramsJson);
        } catch (JsonProcessingException e) {
            logger.warn("无法将请求参数转换为JSON: {}", e.getMessage());
        }

        try {
            // 构建查询参数
            Map<String, Object> params = new HashMap<>();
            params.put("page", page);
            params.put("page_size", pageSize);

            if (advertiserId != null) params.put("advertiser_id", advertiserId);
            if (name != null) params.put("name", name);
            if (effectiveStatus != null) params.put("effective_status", effectiveStatus);
            if (objectives != null) params.put("objectives", objectives);
            if (ids != null) params.put("ids", ids);
            if (billingType != null) params.put("billing_type", billingType);
            if (isRecycled != null) params.put("is_recycled", isRecycled);
            if (campaignId != null) params.put("campaign_id", campaignId);
            if (adStartTime != null) params.put("ad_start_time", adStartTime);
            if (adEndTime != null) params.put("ad_end_time", adEndTime);

            // 调用API获取广告计划列表
            AdsListResponse response = weiboAdsClient.getAdsList(token, params);

            Map<String,Object> map = new HashMap<>();
            map.put("success",true);
            map.put("data",response);
            // 记录成功响应
            try {
                String responseJson = objectMapper.writeValueAsString(map);
                logger.info("广告计划列表请求成功: {}", responseJson);
            } catch (JsonProcessingException e) {
                logger.warn("无法将成功响应转换为JSON: {}", e.getMessage());
            }

            return map;
        } catch (WeiboAdsException e) {
            // 记录错误响应
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message",e.getMessage());
            try {
                String errorJson = objectMapper.writeValueAsString(map);
                logger.error("广告计划列表请求失败: {}", errorJson);
            } catch (JsonProcessingException ex) {
                logger.error("广告计划列表请求失败，且无法转换为JSON: {}", e.getMessage());
            }

            return map;
        }
    }

    /**
     * 获取广告计划列表（简化版）
     * @param token 访问令牌
     * @param page 页码
     * @param pageSize 每页大小
     * @return 广告计划列表
     */
    @GetMapping("/ads/simple-list")
    public Object getSimpleAdsList(
            @RequestParam String token,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer pageSize) {

        try {
            AdsListResponse response = weiboAdsClient.getAdsList(token, page, pageSize);
            return response;
        } catch (WeiboAdsException e) {
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message",e.getMessage());
            return map;
        }
    }

    /**
     * 获取Token的端点
     */
    @GetMapping("/mapi/token")
    public WeiboToken getToken(@RequestParam String code) {
        try {
            return weiboAdsClient.getAccessToken(code);
        } catch (WeiboAdsException e) {
            throw new RuntimeException("获取Token失败", e);
        }
    }

    /**
     * 刷新Token的端点
     */
    @PostMapping("/mapi/token/refresh")
    public WeiboToken refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            return weiboAdsClient.refreshToken(request.getRefreshToken());
        } catch (WeiboAdsException e) {
            throw new RuntimeException("刷新Token失败", e);
        }
    }

    /**
     * 刷新Token请求体
     */
    public static class RefreshTokenRequest {
        private String refreshToken;

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    @GetMapping("/mapi/callback")
    public void handleCallback(
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "state", required = false) String state) {

        // 构建回调请求参数
        CallbackRequest callbackRequest = new CallbackRequest();
        callbackRequest.setCode(code);
        callbackRequest.setState(state);
//        callbackRequest.setError(error);
//        callbackRequest.setErrorDescription(errorDescription);
        System.out.println("code:"+code +"--state:"+state);
        // 处理回调
//        CallbackResult result = callbackService.handleCallback(callbackRequest);

        // 根据处理结果决定响应
//        if (result.isSuccess()) {
//            // 成功：重定向到成功页面
//            String redirectUrl = result.getRedirectUrl() != null ?
//                    result.getRedirectUrl() : "/success.html";
//            return new RedirectView(redirectUrl);
//        } else {
//            // 失败：重定向到错误页面
//            logger.error("微博回调处理失败: {}", result.getMessage());
//            return new RedirectView("/error.html?message=" + result.getMessage());
//        }
    }
}