package org.taojing.redirectapp.vo;

import lombok.Data;

import java.util.List;

@Data
public class AppInfo {
    private String appName;
    private Integer count;
    private List<Long> appIds;
}
