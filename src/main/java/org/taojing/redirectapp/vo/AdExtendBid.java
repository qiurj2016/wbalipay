package org.taojing.redirectapp.vo;

import lombok.Data;

@Data
public class AdExtendBid {
    private Long id;
    private Long adId;
    private Integer extendStatus;
    private Integer extendEndType;
    private String createdAt;
    private String updatedAt;
    private Integer dataVersion;
    private Double extendBudget;
}
