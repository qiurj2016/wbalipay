package org.taojing.redirectapp.vo;

import lombok.Data;

@Data
public class DepthConversion {
    private Long id;
    private Long adId;
    private Integer isDepthConversion;
    private Integer depthConversionStage;
    private Integer depthConversionGoalEncode;
    private Double depthConversionBidAmount;
    private Double depthConversionRate;
    private String createdAt;
    private String updatedAt;
    private Integer dataVersion;
}
