package org.taojing.redirectapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.taojing.redirectapp.service.UrlRotationService;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/app/content")
public class RedirectController {

    @Autowired
    private UrlRotationService urlRotationService;

    /**
     * 重定向到下一个URL
     */
    @GetMapping("/pageIos")
    public String redirectToNextUrl(HttpServletRequest request) {
        // 记录请求信息
        System.out.println("Received request from: " + request.getRemoteAddr());

        // 获取下一个URL并重定向
        String targetUrl = urlRotationService.getNextUrl();
        System.out.println("Redirecting to: " + targetUrl);

        return "redirect:" + targetUrl;
    }

    /**
     * 刷新URL列表
     */
    @GetMapping("/ref")
    @ResponseBody
    public ResponseEntity<String> refreshUrls() {
        int count = urlRotationService.refreshUrls();
        if (count >= 0) {
            return ResponseEntity.ok("成功刷新URL列表，共加载 " + count + " 个URL");
        } else {
            return ResponseEntity.badRequest().body("刷新URL列表失败，请检查文件路径和格式");
        }
    }

    /**
     * 健康检查端点
     */
    @GetMapping("/health")
    @ResponseBody
    public String health() {
        return "Service is running on port 8087. Current URL count: " + urlRotationService.getUrlCount();
    }
}