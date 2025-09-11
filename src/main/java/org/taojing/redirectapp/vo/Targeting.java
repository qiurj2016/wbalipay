package org.taojing.redirectapp.vo;

import lombok.Data;

import java.util.List;

@Data
public class Targeting {
    private Long id;
    private String name;
    private Long adId;
    private Long customerId;
    private Integer explicitContentTargeting;
    private Integer ageMin;
    private Integer ageMax;
    private List<Integer> genders;
    private List<Integer> geoLocations;
    private List<Long> rbd;
    private List<Integer> district;
    private List<AccurateInterest> accurateInterests;
    private List<Integer> userOs;
    private List<Integer> userDevice;
    private Integer userOsVersion;
    private List<Integer> userNetwork;
    private List<AppInfo> appIdList;
    private List<Integer> appCategoryList;
    private List<Integer> loginFrequency;
    private Integer highPotential;
    private Integer redirect;
    // 其他字段可以根据需要添加
}
