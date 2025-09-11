package org.taojing.redirectapp.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class EditAdRequest {
    private String name;
    private Long campaignId;
    private Integer objective;
    private Double dailyBudget;
    private Double bidAmount;
    private Double ocpxBidAmount;
    private Integer billingType;
    private Integer conversionScene;
    private Integer optimizationGoal;
    private Integer transformGoal;
    private List<AutoMessage> autoMessage;
    private Integer deliveryType;
    private Integer deliverySpeed;
    private Integer effectiveStatus;
    private Boolean isAdNative;
    private List<Integer> deliverScope;
    private Subject subject;
    private Targeting targeting;
    private DeliverySchedule deliverySchedule;
    private Boolean isDepthConversion;
    private Integer depthConversionGoalEncode;
    private Double depthConversionRate;
    private Double depthConversionBidAmount;
    private Double reverseSpendCap;
    private AdExtendBid adExtendBid;

    // 其他字段可以根据需要添加
}


