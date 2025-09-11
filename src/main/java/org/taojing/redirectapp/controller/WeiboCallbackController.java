package org.taojing.redirectapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.taojing.redirectapp.WeiboAdsClient;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.*;

import java.util.ArrayList;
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
     * http://666.dgtaojing.com/wb/ads/enhanced-universe-url
     * http://666.dgtaojing.com/wb/ads
     */

    @Autowired(required=true)
    private WeiboAdsClient weiboAdsClient;

    private final ObjectMapper objectMapper;

    public WeiboCallbackController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 增强版修改 universe_url 的接口
     * 专门处理修改不生效的问题
     */
    @GetMapping("/ads/enhanced-universe-url")
    public Object enhancedUpdateUniverseUrl(
            @RequestParam String token,
            @RequestParam Long adId,
            @RequestParam String universeUrl,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String directUrl) {

        try {
            logger.info("增强版修改 universe_url 请求: adId={}, universeUrl={}, name={}, directUrl={}",
                    adId, universeUrl, name, directUrl);

            // 1. 获取广告计划详情
            AdPlan adPlan = weiboAdsClient.getAdPlanDetail(adId, token);
            logger.info("广告计划当前详情: {}", objectMapper.writeValueAsString(adPlan));

            // 2. 检查广告计划状态
            if (adPlan.getEffectiveStatus() == 6) {
                logger.warn("广告计划状态为投放完成(6)，可能需要先暂停计划才能修改");
                // 尝试暂停广告计划
                boolean paused = pauseAdPlan(adId, token);
                if (!paused) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("success",false);
                    map.put("message", "广告计划处于投放完成状态，且暂停失败");
                    return map;
                }
            }

            // 3. 构建完整的编辑请求
            EditAdRequest request = createCompleteEditRequest(adPlan, universeUrl, name, directUrl);

            // 4. 记录完整的请求参数
            String requestJson = objectMapper.writeValueAsString(request);
            logger.info("完整编辑请求: {}", requestJson);

            // 5. 调用API编辑广告计划
            Map<String, Object> response = weiboAdsClient.editAdPlanEnhanced(adId, token, request);

            // 6. 验证修改是否成功
            if (response.containsKey("id") && response.get("id").equals(adId)) {
                // 等待一段时间后再次获取详情确认修改
                Thread.sleep(2000); // 等待2秒让修改生效

                AdPlan updatedAdPlan = weiboAdsClient.getAdPlanDetail(adId, token);
                String actualUniverseUrl = updatedAdPlan.getSubject().getUniverseUrl();

                if (universeUrl.equals(actualUniverseUrl)) {
                    logger.info("universe_url 修改确认成功: {}", actualUniverseUrl);
                    Map<String,Object> map = new HashMap<>();
                    map.put("success",true);
                    map.put("message", "universe_url 修改成功");
                    map.put("actual_universe_url", actualUniverseUrl);
                    map.put("data", updatedAdPlan);

                    return map;
                } else {
                    logger.warn("universe_url 修改未生效。期望: {}, 实际: {}", universeUrl, actualUniverseUrl);

                    // 尝试其他方法修改
                    return tryAlternativeUpdateMethods(adId, token, universeUrl, adPlan);
                }
            } else {
                logger.error("API返回成功但未包含预期的ID: {}", response);
                Map<String,Object> map = new HashMap<>();
                map.put("success",false);
                map.put("message", "API返回成功但未包含预期的ID");
                map.put("response", response);
                return map;
            }
        } catch (Exception e) {
            logger.error("修改 universe_url 失败: {}", e.getMessage(), e);
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message", "修改 universe_url 失败: " + e.getMessage());
            return map;
        }
    }

    /**
     * 暂停广告计划
     */
    private boolean pauseAdPlan(Long adId, String token) {
        try {
            EditAdRequest request = new EditAdRequest();
            request.setEffectiveStatus(2); // 2表示暂停

            Map<String, Object> response = weiboAdsClient.editAdPlanEnhanced(adId, token, request);
            return response.containsKey("id") && response.get("id").equals(adId);
        } catch (Exception e) {
            logger.error("暂停广告计划失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 创建完整的编辑请求
     */
    private EditAdRequest createCompleteEditRequest(AdPlan adPlan, String universeUrl, String name, String directUrl) {
        EditAdRequest request = new EditAdRequest();

        // 设置所有必填字段
        request.setName(StringUtils.hasText(name) ? name : adPlan.getName());
        request.setCampaignId(adPlan.getCampaignId());
        request.setObjective(adPlan.getObjective());
        request.setDailyBudget(adPlan.getDailyBudget());
        request.setBidAmount(adPlan.getBidAmount());
        request.setBillingType(adPlan.getBillingType());
        request.setOptimizationGoal(adPlan.getOptimizationGoal());
        request.setDeliveryType(adPlan.getDeliveryType());
        request.setDeliverySpeed(adPlan.getDeliverySpeed());

        // 设置投放范围
        List<Integer> deliverScope = new ArrayList<>();
        deliverScope.add(adPlan.getDeliverScope());
        request.setDeliverScope(deliverScope);

        // 创建标的对象，包含所有必要字段
        Subject subject = new Subject();
        subject.setObjType(adPlan.getSubject().getObjType());
        subject.setObjUrl(adPlan.getSubject().getObjUrl());
        subject.setAppType(adPlan.getSubject().getAppType());
        subject.setAppId(adPlan.getSubject().getAppId());
        subject.setIsAppStoreDirect(adPlan.getSubject().getIsAppStoreDirect());
        subject.setAppWm(adPlan.getSubject().getAppWm());
        subject.setDirectUrl(StringUtils.hasText(directUrl) ? directUrl : adPlan.getSubject().getDirectUrl());
        subject.setDownloadUrl(adPlan.getSubject().getDownloadUrl());
        subject.setIsDirect(adPlan.getSubject().getIsDirect());
        subject.setDirectType(adPlan.getSubject().getDirectType());
        subject.setConvertMonitorType(adPlan.getSubject().getConvertMonitorType());
        subject.setMonitorApi(adPlan.getSubject().getMonitorApi());

        // 设置要修改的 universe_url
        subject.setUniverseUrl(universeUrl);

        request.setSubject(subject);

        return request;
    }

    /**
     * 尝试其他方法修改 universe_url
     */
    private Object tryAlternativeUpdateMethods(Long adId, String token, String universeUrl, AdPlan adPlan) {
        try {
            logger.info("尝试替代方法修改 universe_url");

            // 方法1: 只修改 universe_url，不修改其他字段
            EditAdRequest minimalRequest = new EditAdRequest();
            Subject subject = new Subject();
            subject.setUniverseUrl(universeUrl);
            minimalRequest.setSubject(subject);

            Map<String, Object> response = weiboAdsClient.editAdPlanEnhanced(adId, token, minimalRequest);

            if (response.containsKey("id") && response.get("id").equals(adId)) {
                Thread.sleep(2000);
                AdPlan updatedAdPlan = weiboAdsClient.getAdPlanDetail(adId, token);
                String actualUniverseUrl = updatedAdPlan.getSubject().getUniverseUrl();

                if (universeUrl.equals(actualUniverseUrl)) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("success",false);
                    map.put("message", "使用最小请求修改 universe_url 成功");
                    map.put("actual_universe_url", actualUniverseUrl);
                    return map;
                }
            }

            // 方法2: 尝试使用不同的字段组合
            return tryDifferentFieldCombinations(adId, token, universeUrl, adPlan);

        } catch (Exception e) {
            logger.error("替代方法修改 universe_url 失败: {}", e.getMessage());
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message", "所有修改方法均失败: " + e.getMessage());
            return map;
        }
    }

    /**
     * 尝试不同的字段组合
     */
    private Object tryDifferentFieldCombinations(Long adId, String token, String universeUrl, AdPlan adPlan) {
        try {
            logger.info("尝试不同的字段组合修改 universe_url");

            // 组合1: 只修改 universe_url 和 direct_url
            EditAdRequest request1 = new EditAdRequest();
            Subject subject1 = new Subject();
            subject1.setUniverseUrl(universeUrl);
            subject1.setDirectUrl(adPlan.getSubject().getDirectUrl());
            request1.setSubject(subject1);

            Map<String, Object> response1 = weiboAdsClient.editAdPlanEnhanced(adId, token, request1);

            if (response1.containsKey("id") && response1.get("id").equals(adId)) {
                Thread.sleep(2000);
                AdPlan updatedAdPlan = weiboAdsClient.getAdPlanDetail(adId, token);
                String actualUniverseUrl = updatedAdPlan.getSubject().getUniverseUrl();

                if (universeUrl.equals(actualUniverseUrl)) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("success",true);
                    map.put("message", "使用 universe_url + direct_url 组合修改成功");
                    map.put("actual_universe_url", actualUniverseUrl);
                    return map;
                }
            }

            // 组合2: 修改 universe_url 和 obj_url
            EditAdRequest request2 = new EditAdRequest();
            Subject subject2 = new Subject();
            subject2.setUniverseUrl(universeUrl);
            subject2.setObjUrl(adPlan.getSubject().getObjUrl());
            request2.setSubject(subject2);

            Map<String, Object> response2 = weiboAdsClient.editAdPlanEnhanced(adId, token, request2);

            if (response2.containsKey("id") && response2.get("id").equals(adId)) {
                Thread.sleep(2000);
                AdPlan updatedAdPlan = weiboAdsClient.getAdPlanDetail(adId, token);
                String actualUniverseUrl = updatedAdPlan.getSubject().getUniverseUrl();

                if (universeUrl.equals(actualUniverseUrl)) {
                    Map<String,Object> map = new HashMap<>();
                    map.put("success",true);
                    map.put("message", "使用 universe_url + obj_url 组合修改成功");
                    map.put("actual_universe_url", actualUniverseUrl);
                    return map;
                }
            }

            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message", "所有字段组合尝试均失败");
            return map;

        } catch (Exception e) {
            logger.error("字段组合尝试失败: {}", e.getMessage());
            Map<String,Object> map = new HashMap<>();
            map.put("success",false);
            map.put("message", "字段组合尝试失败: " + e.getMessage());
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