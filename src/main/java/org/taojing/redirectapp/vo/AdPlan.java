package org.taojing.redirectapp.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AdPlan {
    private Long id;
    private String name;
    private Long campaignId;
    private Integer objective;
    private Double dailyBudget;
    private Double reverseDailyBudget;
    private String reverseOcpxBidAmountDate;
    private Integer deliveryType;
    private Integer deliverySpeed;
    private Double bidAmount;
    private Double ocpxBidAmount;
    private Integer billingType;
    private Integer optimizationGoal;
    private Integer transformGoal;
    private Integer configuredStatus;
    private Integer effectiveStatus;
    private Integer deliverScope;
    private Integer isRecycled;
    private String recycleDatetime;
    private Integer oauth2Id;
    private String createdAt;
    private String updatedAt;
    private Integer version;
    private Integer guaranteeStatus;
    private Integer isGesture;
    private Integer brandPartnerSwitch;
    private Boolean canAddCreative;
    private Boolean isEdit;
    private Integer learnStatus;
    private List<Map<String, Object>> autoMessage;
    private DepthConversion depthConversion;
    private Subject subject;
    private Targeting targeting;
    private DeliverySchedule deliverySchedule;
    private AdExtendBid adExtendBid;
    private Campaign campaign;

    // 其他字段可以根据需要添加
}
