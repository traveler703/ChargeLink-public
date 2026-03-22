package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "支付记录实体类，对应数据库中的 payment 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {

    @Schema(description = "支付ID（主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long paymentId;

    @Schema(description = "用户ID", example = "1001", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "消费类型", example = "battery_plan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(description = "关联的业务ID", example = "2001")
    private Long relatedId;

    @Schema(description = "支付金额", example = "199.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal amount;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "完成时间（支付时间）")
    private LocalDateTime finishTime;

    @Schema(description = "支付方式", example = "支付宝")
    private String paymentMethod;
}

