package org.taojing.redirectapp.vo;

import lombok.Data;

@Data
public class Campaign {
    private Long id;
    private String name;
    private Integer objective;
    private Long customerId;
    private Integer effectiveStatus;
    private Integer configuredStatus;
    private Integer budgetType;
    private Double lifetimeBudget;
    private Double dailyBudget;
    private Integer isRecycled;
    private String recycleDatetime;
    private Integer adBuilder;
    private Integer oauth2Id;
    private String createdAt;
    private String updatedAt;
    private Integer version;
    private Integer fundType;
    private Integer adDeliveryType;
}
