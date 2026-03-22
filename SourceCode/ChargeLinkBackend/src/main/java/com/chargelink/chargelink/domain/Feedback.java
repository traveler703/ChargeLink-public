package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "用户反馈实体类，对应数据库中的 Feedback 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Feedback {
    
    @Schema(description = "反馈ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long feedbackId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "充电订单ID", example = "1")
    private Long rechargeOrderId;

    @Schema(description = "换电订单ID", example = "1")
    private Long swapOrderId;

    @Schema(description = "订单编号", example = "C2025112400000028")
    private String orderNo;

    @Schema(description = "反馈类型", example = "complaint")
    private String feedbackType;

    @Schema(description = "反馈标题", example = "充电桩无法使用")
    private String title;

    @Schema(description = "反馈描述", example = "扫码后设备无响应，无法启动充电")
    private String description;

    @Schema(description = "图片URL列表", example = "url1,url2,url3")
    private String imageUrls;

    @Schema(description = "联系方式", example = "13800138000")
    private String contactInfo;

    @Schema(description = "处理状态", example = "pending")
    private String status;

    @Schema(description = "管理员备注")
    private String adminNotes;

    @Schema(description = "用户评分", example = "4.5")
    private BigDecimal userRating;

    @Schema(description = "用户跟进内容")
    private String userFollowup;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "解决时间")
    private LocalDateTime resolvedTime;
    
    // 新增管理端需要的字段
    @Schema(description = "用户姓名", example = "张三")
    private String userName;
    
    @Schema(description = "关联工单ID", example = "1")
    private Long workOrderId;
    
    @Schema(description = "站点信息", example = "XX小区充电站")
    private String stationHint;
    
    @Schema(description = "站点ID", example = "1")
    private Long stationId;
    
  }