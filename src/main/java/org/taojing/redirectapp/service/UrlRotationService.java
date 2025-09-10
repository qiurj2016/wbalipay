package org.taojing.redirectapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.taojing.redirectapp.config.UrlConfiguration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class UrlRotationService {
    private static final Logger logger = LoggerFactory.getLogger(UrlRotationService.class);

    private List<String> urls = new ArrayList<>();
    private final AtomicInteger currentIndex = new AtomicInteger(0);

    @Autowired
    private UrlConfiguration urlConfiguration;

    /**
     * 初始化URL列表
     */
    public void initUrls() {
        refreshUrls();
    }

    /**
     * 刷新URL列表
     * @return 成功加载的URL数量
     */
    public int refreshUrls() {
        try {
            List<String> newUrls = Files.readAllLines(Paths.get(urlConfiguration.getUrlsFile()))
                    .stream()
                    .filter(line -> !line.trim().isEmpty() && !line.startsWith("#"))
                    .collect(Collectors.toList());

            synchronized (this) {
                this.urls = newUrls;
                this.currentIndex.set(0);
            }

            logger.info("成功加载 {} 个URL", newUrls.size());
            return newUrls.size();
        } catch (IOException e) {
            logger.error("读取URL文件失败: {}", e.getMessage());
            return -1;
        }
    }

    /**
     * 获取下一个URL
     * @return URL字符串
     */
    public String getNextUrl() {
        if (urls.isEmpty()) {
            return "https://www.taobao.com"; // 默认URL
        }

        int index;
        synchronized (this) {
            index = currentIndex.getAndIncrement();
            if (index >= urls.size()) {
                currentIndex.set(0);
                index = 0;
            }
        }

        return urls.get(index);
    }

    /**
     * 获取当前URL数量
     * @return URL数量
     */
    public int getUrlCount() {
        return urls.size();
    }
}