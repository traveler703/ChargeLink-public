package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.chargelink.chargelink.config.LocalDateTimeDeserializer;
import java.time.LocalDateTime;

@Schema(description = "计费策略实体类，对应数据库中的 PriceStrategy 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceStrategy {
    
    @Schema(description = "策略ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long policyId;

    @Schema(description = "管理员ID", example = "1")
    private Long adminId;

    @Schema(description = "策略名称", example = "高峰时段充电策略")
    private String policyName;

    @Schema(description = "适用资源类型", example = "charging_pile")
    private String applicableResource;

    @Schema(description = "策略类型（适用范围）", example = "district", allowableValues = {"default", "city", "district"})
    private String type;

    @Schema(description = "适用省份/直辖市", example = "江苏省")
    private String province;

    @Schema(description = "适用城市", example = "上海市")
    private String city;

    @Schema(description = "适用区县", example = "浦东新区")
    private String district;

    @Schema(description = "是否默认策略（1 为默认，0 为非默认）", example = "0")
    private Boolean isDefault;

    @Schema(description = "策略描述", example = "高峰时段充电价格上浮20%")
    private String description;
    
    @Schema(
        description = "规则定义（JSON格式字符串）。支持三种策略类型：\n\n" +
                     "标准定价策略（standard）：\n" +
                     "- 对于 charging_pile（充电桩）: 包含 basePrice、peakPrice 和 peakHours\n" +
                     "- 对于 charging_cabinet（换电柜）: 包含 hourlyPrice（每小时价格）\n\n" +
                     "月套餐策略（monthly）: 包含 count（折扣比例，如 0.9 表示9折）\n\n" +
                     "次数套餐策略（count）: 包含 count（次数）\n\n" +
                     "注意：此字段必须是字符串类型，需要将 JSON 对象转义为字符串。",
        example = "{\"type\":\"standard\",\"basePrice\":1.5,\"peakPrice\":2.0,\"peakHours\":[{\"start\":\"08:00\",\"end\":\"12:00\"}]}"
    )
    private String ruleDefinition;

    @Schema(description = "生效时间")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime effectiveDate;

    @Schema(description = "过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime expiryDate;

    @Schema(description = "策略状态", example = "active")
    private String status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime createdTime;
}