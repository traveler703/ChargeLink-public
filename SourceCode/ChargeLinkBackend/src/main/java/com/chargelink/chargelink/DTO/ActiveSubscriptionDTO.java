package com.chargelink.chargelink.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "用户活跃订阅信息DTO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActiveSubscriptionDTO {

    @Schema(description = "订阅ID", example = "1")
    private Long subscriptionId;

    @Schema(description = "套餐名称", example = "标准充电套餐")
    private String planName;

    @Schema(description = "生效时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;
}

