package com.chargelink.chargelink.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Schema(description = "电池存放记录实体类，对应数据库中的 BatteryStorageRecord 表")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatteryStorageRecord {
    
    @Schema(description = "记录ID（数据库主键，自增）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long recordId;

    @Schema(description = "槽位ID", example = "1")
    private Long slotId;

    @Schema(description = "电池ID", example = "1")
    private Long batteryId;

    @Schema(description = "存放时间")
    private LocalDateTime storedTime;

    @Schema(description = "取出时间")
    private LocalDateTime removedTime;

    @Schema(description = "存放时长(分钟)", example = "120")
    private transient Long storageDuration;
    
    /**
     * 获取存放时长（分钟）
     */
    public Long getStorageDuration() {
        if (storedTime == null || removedTime == null) {
            return 0L;
        }
        return java.time.Duration.between(storedTime, removedTime).toMinutes();
    }
}