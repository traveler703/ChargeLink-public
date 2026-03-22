package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.PriceStrategyService;
import com.chargelink.chargelink.domain.PriceStrategy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Tag(name = "price-strategy", description = "计费策略管理接口")
@RestController
@RequestMapping("/api")
public class PriceStrategyController {
    
    @Autowired
    private PriceStrategyService priceStrategyService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有计费策略", description = "从数据库中获取所有计费策略数据")
    @GetMapping("/price-strategies")
    public CommonResult<?> getAllPriceStrategies() {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getAllPriceStrategies();
            return CommonResult.success(priceStrategies);
        } catch (Exception e) {
            log.error("获取计费策略列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取计费策略列表失败");
        }
    }

    @Operation(summary = "根据ID获取计费策略", description = "根据策略ID获取详细信息")
    @GetMapping("/price-strategies/{policyId}")
    public CommonResult<?> getPriceStrategyById(@PathVariable Long policyId) {
        try {
            PriceStrategy priceStrategy = priceStrategyService.getPriceStrategyById(policyId);
            return CommonResult.success(priceStrategy);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取计费策略信息失败, policyId: {}", policyId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取计费策略信息失败");
        }
    }

    @Operation(summary = "根据管理员ID获取计费策略", description = "根据管理员ID获取其创建的计费策略")
    @GetMapping("/price-strategies/admin/{adminId}")
    public CommonResult<?> getPriceStrategiesByAdminId(@PathVariable Long adminId) {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getPriceStrategiesByAdminId(adminId);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取管理员计费策略失败, adminId: {}", adminId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据资源类型获取计费策略", description = "根据资源类型获取相关计费策略")
    @GetMapping("/price-strategies/resource/{applicableResource}")
    public CommonResult<?> getPriceStrategiesByResourceType(@PathVariable String applicableResource) {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getPriceStrategiesByResourceType(applicableResource);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据资源类型获取计费策略失败, applicableResource: {}", applicableResource, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据条件筛选计费策略", description = "支持按类型、省份、城市、区县等条件筛选计费策略")
    @GetMapping("/price-strategies/filter")
    public CommonResult<?> getPriceStrategiesByFilters(
            @RequestParam(required = false) String applicableResource,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district) {
        try {
            // 如果applicableResource为空，默认使用charging_pile
            if (applicableResource == null || applicableResource.trim().isEmpty()) {
                applicableResource = "charging_pile";
            }
            
            List<PriceStrategy> priceStrategies = priceStrategyService.getPriceStrategiesByFilters(
                    applicableResource, type, province, city, district);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据条件筛选计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据状态获取计费策略", description = "根据状态获取计费策略列表")
    @GetMapping("/price-strategies/status/{status}")
    public CommonResult<?> getPriceStrategiesByStatus(@PathVariable String status) {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getPriceStrategiesByStatus(status);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态获取计费策略失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取所有活跃计费策略", description = "获取所有状态为活跃的计费策略")
    @GetMapping("/price-strategies/default")
    public CommonResult<?> getDefaultPriceStrategies() {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getDefaultPriceStrategies();
            return CommonResult.success(priceStrategies);
        } catch (Exception e) {
            log.error("获取默认计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取所有活跃计费策略", description = "获取所有活跃的计费策略")
    @GetMapping("/price-strategies/active")
    public CommonResult<?> getActivePriceStrategies() {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getActivePriceStrategies();
            return CommonResult.success(priceStrategies);
        } catch (Exception e) {
            log.error("获取活跃计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取已过期计费策略", description = "获取所有已过期的计费策略")
    @GetMapping("/price-strategies/expired")
    public CommonResult<?> getExpiredPriceStrategies() {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getExpiredPriceStrategies();
            return CommonResult.success(priceStrategies);
        } catch (Exception e) {
            log.error("获取已过期计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取即将过期计费策略", description = "获取在指定天数内即将过期的计费策略")
    @GetMapping("/price-strategies/expiring-soon/{days}")
    public CommonResult<?> getPriceStrategiesExpiringSoon(@PathVariable int days) {
        try {
            List<PriceStrategy> priceStrategies = priceStrategyService.getPriceStrategiesExpiringSoon(days);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取即将过期计费策略失败, days: {}", days, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取资源的可用计费策略", description = "获取指定资源类型的第一个可用计费策略（状态为active且在有效期内）")
    @GetMapping("/price-strategies/default/{applicableResource}")
    public CommonResult<?> getDefaultPriceStrategyByResource(@PathVariable String applicableResource) {
        try {
            PriceStrategy priceStrategy = priceStrategyService.getDefaultPriceStrategyByResource(applicableResource);
            return CommonResult.success(priceStrategy);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取默认计费策略失败, applicableResource: {}", applicableResource, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取适用的计费策略", description = "获取指定资源类型在当前时间适用的计费策略")
    @GetMapping("/price-strategies/applicable/{applicableResource}")
    public CommonResult<?> getApplicablePriceStrategies(
            @PathVariable String applicableResource,
            @RequestParam(required = false) String currentTime) {
        try {
            LocalDateTime time = currentTime != null ? 
                LocalDateTime.parse(currentTime, DATE_TIME_FORMATTER) : null;
            List<PriceStrategy> priceStrategies = priceStrategyService.getApplicablePriceStrategies(applicableResource, time);
            return CommonResult.success(priceStrategies);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取适用的计费策略失败, applicableResource: {}", applicableResource, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查策略名称是否存在", description = "检查策略名称是否已存在")
    @GetMapping("/price-strategies/check-name")
    public CommonResult<?> isPolicyNameExists(
            @RequestParam String policyName,
            @RequestParam(required = false) Long excludePolicyId) {
        try {
            boolean exists = priceStrategyService.isPolicyNameExists(policyName, excludePolicyId);
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查策略名称是否存在失败, policyName: {}", policyName, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计计费策略数量", description = "根据状态统计计费策略数量")
    @GetMapping("/price-strategies/count/{status}")
    public CommonResult<?> countPriceStrategiesByStatus(@PathVariable String status) {
        try {
            int count = priceStrategyService.countPriceStrategiesByStatus(status);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计计费策略数量失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加充电桩计费策略", description = "仅支持为充电桩（charging_pile）创建计费策略")
    @PostMapping(value = "/price-strategies", consumes = MediaType.APPLICATION_JSON_VALUE)
    public CommonResult<?> addPriceStrategy(@RequestBody PriceStrategy priceStrategy, HttpServletRequest request) {
        try {
            // 记录请求信息
            log.info("接收到添加计费策略请求: Content-Type={}", request.getContentType());
            log.info("接收到添加计费策略请求: policyName={}, type={}, province={}, city={}, district={}", 
                    priceStrategy != null ? priceStrategy.getPolicyName() : "null", 
                    priceStrategy != null ? priceStrategy.getType() : "null", 
                    priceStrategy != null ? priceStrategy.getProvince() : "null", 
                    priceStrategy != null ? priceStrategy.getCity() : "null", 
                    priceStrategy != null ? priceStrategy.getDistrict() : "null");
            log.info("完整请求对象: {}", priceStrategy);
            
            // 检查对象是否为null
            if (priceStrategy == null) {
                log.error("priceStrategy对象为null，JSON反序列化可能失败");
                throw new IllegalArgumentException("请求体不能为空");
            }
            
            // type字段验证
            if (priceStrategy.getType() == null || priceStrategy.getType().trim().isEmpty()) {
                log.warn("type字段为空或null, priceStrategy: {}", priceStrategy);
                throw new IllegalArgumentException("策略类型(type)不能为空，必须是: default, city, district 之一");
            }
            
            String type = priceStrategy.getType().trim();
            if (!"default".equals(type) && !"city".equals(type) && !"district".equals(type)) {
                throw new IllegalArgumentException("策略类型无效，必须是: default, city, district 之一");
            }

            // 强制设置为充电桩策略
            priceStrategy.setApplicableResource("charging_pile");

            int result = priceStrategyService.addPriceStrategy(priceStrategy);
            if (result > 0) {
                return CommonResult.success("计费策略添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "计费策略添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新计费策略", description = "根据策略ID更新计费策略信息")
    @PutMapping("/price-strategies/{policyId}")
    public CommonResult<?> updatePriceStrategy(@PathVariable Long policyId, @RequestBody PriceStrategy priceStrategy) {
        try {
            priceStrategy.setPolicyId(policyId);
            int result = priceStrategyService.updatePriceStrategy(priceStrategy);
            if (result > 0) {
                return CommonResult.success("计费策略更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "计费策略更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新计费策略失败, policyId: {}", policyId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新计费策略状态", description = "根据策略ID更新状态")
    @PutMapping("/price-strategies/{policyId}/status")
    public CommonResult<?> updatePriceStrategyStatus(
            @PathVariable Long policyId, 
            @RequestParam String status) {
        try {
            int result = priceStrategyService.updatePriceStrategyStatus(policyId, status);
            if (result > 0) {
                return CommonResult.success("计费策略状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "计费策略状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新计费策略状态失败, policyId: {}, status: {}", policyId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "停止计费策略", description = "停止指定策略，设置状态为inactive并记录失效时间")
    @PutMapping("/price-strategies/{policyId}/stop")
    public CommonResult<?> stopPriceStrategy(@PathVariable Long policyId) {
        try {
            int result = priceStrategyService.stopPriceStrategy(policyId);
            if (result > 0) {
                return CommonResult.success("计费策略已停止");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "停止计费策略失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("停止计费策略失败, policyId: {}", policyId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "处理过期计费策略", description = "批量处理已过期的计费策略")
    @PutMapping("/price-strategies/expire")
    public CommonResult<?> expirePriceStrategies(@RequestParam(required = false) String currentTime) {
        try {
            LocalDateTime time = currentTime != null ? 
                LocalDateTime.parse(currentTime, DATE_TIME_FORMATTER) : null;
            int result = priceStrategyService.expirePriceStrategies(time);
            return CommonResult.success("过期计费策略处理完成，共处理 " + result + " 个策略");
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("处理过期计费策略失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除计费策略", description = "根据策略ID删除指定计费策略")
    @DeleteMapping("/price-strategies/{policyId}")
    public CommonResult<?> deletePriceStrategy(@PathVariable Long policyId) {
        try {
            int result = priceStrategyService.deletePriceStrategy(policyId);
            if (result > 0) {
                return CommonResult.success("计费策略删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "计费策略删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除计费策略失败, policyId: {}", policyId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}