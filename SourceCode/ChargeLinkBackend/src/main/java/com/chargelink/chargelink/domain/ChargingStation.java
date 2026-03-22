package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "充电站实体类，对应数据库中的 ChargingStation 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChargingStation {
    
    @Schema(description = "充电站ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long stationId;

    @Schema(description = "充电站名称", example = "中关村充电站")
    private String stationName;

    @Schema(description = "位置地址", example = "北京市海淀区中关村大街1号")
    private String locationAddress;

    @Schema(description = "国家", example = "中国")
    private String country;

    @Schema(description = "省份", example = "北京市")
    private String province;

    @Schema(description = "城市", example = "北京市")
    private String city;

    @Schema(description = "区县", example = "海淀区")
    private String district;

    @Schema(description = "GPS坐标", example = "116.4074,39.9042")
    private String gpsCoordinates;

    @Schema(description = "充电站类型", example = "integrated")
    private String stationType;

    @Schema(description = "状态", example = "operational")
    private String status;

    @Schema(description = "运营时间", example = "00:00-24:00")
    private String operationHours;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactPhone;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;
}