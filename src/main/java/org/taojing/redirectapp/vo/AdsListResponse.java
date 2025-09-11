package org.taojing.redirectapp.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AdsListResponse {
    private Integer page;
    private Integer pageSize;
    private Integer pageTotal;
    private Integer total;
    private List<AdPlan> list;
}

