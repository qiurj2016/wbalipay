package org.taojing.redirectapp.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.taojing.redirectapp.WeiboAdsClient;
import org.taojing.redirectapp.exception.WeiboAdsException;
import org.taojing.redirectapp.vo.CallbackRequest;
import org.taojing.redirectapp.vo.CallbackResult;
import org.taojing.redirectapp.vo.WeiboToken;

@RestController
@RequestMapping("/wb/mapi")
public class WeiboCallbackController {
    private static final Logger logger = LoggerFactory.getLogger(WeiboCallbackController.class);

//    private final WeiboCallbackService callbackService;

//    public WeiboCallbackController(WeiboCallbackService callbackService) {
//        this.callbackService = callbackService;
//    }
    /**
     * http://666.dgtaojing.com/wb/mapi/callback
     * http://666.dgtaojing.com/wb/mapi/token?code=
     */

    @Autowired(required=true)
    private WeiboAdsClient weiboAdsClient;

    /**
     * 获取Token的端点
     */
    @GetMapping("/token")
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
    @PostMapping("/token/refresh")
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

    @GetMapping("/callback")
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