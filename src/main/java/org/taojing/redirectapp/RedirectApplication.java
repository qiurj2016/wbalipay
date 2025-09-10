package org.taojing.redirectapp;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.taojing.redirectapp.service.UrlRotationService;

import javax.annotation.PostConstruct;

@SpringBootApplication
public class RedirectApplication {

    @Autowired
    private UrlRotationService urlRotationService;

    public static void main(String[] args) {
        SpringApplication.run(RedirectApplication.class, args);
    }

    @PostConstruct
    public void init() {
        // 应用启动时初始化URL列表
        urlRotationService.initUrls();
    }
}