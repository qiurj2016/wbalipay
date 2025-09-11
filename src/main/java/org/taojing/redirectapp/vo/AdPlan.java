package org.taojing.redirectapp.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdPlan {
    private Long id;
    private String name;

    @JsonProperty("customer_id") // 添加JSON字段映射
    private Long customerId;
    @JsonProperty("campaign_id")
    private Long campaignId;
    private Integer objective;
    @JsonProperty("daily_budget")
    private Double dailyBudget;

    @JsonProperty("guaranteed_delivery")
    private Integer guaranteedDelivery;

    @JsonProperty("reverse_daily_budget")
    private Double reverseDailyBudget;

    @JsonProperty("delivery_type")
    private Integer deliveryType;

    @JsonProperty("delivery_speed")
    private Integer deliverySpeed;

    @JsonProperty("is_autobid")
    private Integer isAutobid;

    @JsonProperty("bid_amount")
    private Double bidAmount;

    @JsonProperty("ocpx_bid_amount")
    private Double ocpxBidAmount;

    @JsonProperty("reverse_ocpx_bid_amount")
    private Double reverseOcpxBidAmount;

    @JsonProperty("reverse_ocpx_bid_amount_date")
    private String reverseOcpxBidAmountDate;

    @JsonProperty("billing_type")
    private Integer billingType;

    @JsonProperty("optimization_goal")
    private Integer optimizationGoal;

    @JsonProperty("transform_goal")
    private String transformGoal;

    @JsonProperty("ocpx_optimization_goal")
    private Integer ocpxOptimizationGoal;

    @JsonProperty("auto_message")
    private List<Map<String, Object>> autoMessage;

    private List<Integer> ssp;

    private List<Integer> psid;

    private Integer fepsid;

    @JsonProperty("except_psid")
    private List<Integer> exceptPsid;

    private String store;

    @JsonProperty("configured_status")
    private Integer configuredStatus;

    @JsonProperty("effective_status")
    private Integer effectiveStatus;

    @JsonProperty("deliver_scope")
    private List<Integer> deliverScope;

    @JsonProperty("mid_source")
    private Integer midSource;

    @JsonProperty("is_recycled")
    private Integer isRecycled;

    @JsonProperty("recycle_datetime")
    private String recycleDatetime;

    @JsonProperty("ad_builder")
    private Integer adBuilder;

    @JsonProperty("oauth2_id")
    private Integer oauth2Id;

    @JsonProperty("fanstop_bid_price")
    private Double fanstopBidPrice;

    @JsonProperty("created_at")
    private String createdAt;

    @JsonProperty("updated_at")
    private String updatedAt;

    private Integer version;

    @JsonProperty("is_programmatic")
    private Integer isProgrammatic;

    @JsonProperty("is_gesture")
    private Integer isGesture;

    @JsonProperty("version_id")
    private Long versionId;

    @JsonProperty("ad_ud_type")
    private Integer adUdType;

    @JsonProperty("data_version")
    private Integer dataVersion;

    @JsonProperty("brand_partner_switch")
    private Integer brandPartnerSwitch;

    @JsonProperty("fund_type")
    private Integer fundType;

    @JsonProperty("fund_contract_id")
    private List<Integer> fundContractId;

    @JsonProperty("create_type")
    private Integer createType;

    @JsonProperty("senior_creative_style_list")
    private List<Object> seniorCreativeStyleList;

    @JsonProperty("ad_delivery_type")
    private Integer adDeliveryType;

    @JsonProperty("ad_bite")
    private Integer adBite;

    @JsonProperty("conversion_scene")
    private Integer conversionScene;

    @JsonProperty("ad_native_style")
    private Integer adNativeStyle;

    private List<Object> extend;

    @JsonProperty("native_rec")
    private Integer nativeRec;

    @JsonProperty("lifetime_budget")
    private Double lifetimeBudget;

    @JsonProperty("specific_status")
    private Integer specificStatus;

    private Targeting targeting;

    @JsonProperty("targeting_rbd_extend")
    private List<Object> targetingRbdExtend;

    @JsonProperty("delivery_schedule")
    private List<DeliverySchedule> deliverySchedule;

    @JsonProperty("depth_conversion")
    private DepthConversion depthConversion;

    private Subject subject;

    @JsonProperty("learning_inner_status")
    private Map<String, Object> learningInnerStatus;

    @JsonProperty("ad_extend_bid")
    private AdExtendBid adExtendBid;

    @JsonProperty("learning_status")
    private Integer learningStatus;

    private Integer guaranteeStatus;
    private Boolean canAddCreative;
    private Boolean isEdit;
    private Integer learnStatus;
    private Campaign campaign;

    // 其他字段可以根据需要添加
}
