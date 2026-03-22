package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.SubscriptionService;
import com.chargelink.chargelink.DTO.ActiveSubscriptionDTO;

import java.util.List;

@Slf4j
@Tag(name = "subscription", description = "用户订阅管理接口")
@RestController
@RequestMapping("/api")
public class SubscriptionController {
    
    @Autowired
    private SubscriptionService subscriptionService;

    @Operation(
        summary = "获取用户活跃订阅", 
        description = "获取指定用户的活跃订阅列表，返回套餐名称、生效时间和结束时间。\n\n" +
                     "参数说明：\n" +
                     "- userId: 用户ID（必需）\n\n" +
                     "返回说明：\n" +
                     "- subscriptionId: 订阅ID\n" +
                     "- planName: 套餐名称\n" +
                     "- startTime: 生效时间\n" +
                     "- endTime: 结束时间"
    )
    @GetMapping("/subscriptions/active")
    public CommonResult<List<ActiveSubscriptionDTO>> getActiveSubscriptions(@RequestParam Long userId) {
        try {
            if (userId == null || userId <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "用户ID不能为空或小于等于0");
            }

            List<ActiveSubscriptionDTO> subscriptions = subscriptionService.getActiveSubscriptions(userId);
            return CommonResult.success(subscriptions);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户活跃订阅失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}
