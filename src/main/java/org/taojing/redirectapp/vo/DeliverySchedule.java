package org.taojing.redirectapp.vo;

import lombok.Data;

import java.util.List;

@Data
public class DeliverySchedule {
    private Long id;
    private Long adId;
    private String startTime;
    private String stopTime;
    private Integer dailyDeliveryType;
    private List<List<Integer>> hourlyPerWeek;
    private String createdAt;
    private String updatedAt;
    private Integer configuredStatus;
    private Integer effectiveStatus;
    private Integer dataVersion;
    private Long customerId;

}
