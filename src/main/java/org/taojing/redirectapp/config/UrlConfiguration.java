package org.taojing.redirectapp.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "app")
@Validated
public class UrlConfiguration {

    @NotEmpty
    private String urlsFile;

    private List<String> whitelistPaths;

    // Getters and Setters
    public String getUrlsFile() {
        return urlsFile;
    }

    public void setUrlsFile(String urlsFile) {
        this.urlsFile = urlsFile;
    }

    public List<String> getWhitelistPaths() {
        return whitelistPaths;
    }

    public void setWhitelistPaths(List<String> whitelistPaths) {
        this.whitelistPaths = whitelistPaths;
    }
}