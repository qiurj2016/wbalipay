package org.taojing.redirectapp.vo;

import lombok.Data;

import java.util.List;

@Data
public class Subject {
    private Long id;
    private String name;
    private Long adId;
    private Long customerId;
    private Integer objType;
    private String objUrl;
    private Integer appType;
    private Long appId;
    private Boolean isAppStoreDirect;
    private String appWm;
    private String directUrl;
    private String downloadUrl;
    private Integer isDirect;
    private Integer directType;
    private Integer convertMonitorType;
    private Integer collectType;
    private String monitorApi;
    private MiniProgram miniProgram;
    private String createdAt;
    private String updatedAt;
    private String topicName;
    private String shopProductId;
    private String universeUrl;
    private String harmonyApplink;
    private String monitorMiniProgramId;
    private List<String> monitorMiniProgramMacro;
    private Long assetCommodityId;
    private String monitorAssetsId;
    private String urlH5;
    private Integer commodityType;
}
