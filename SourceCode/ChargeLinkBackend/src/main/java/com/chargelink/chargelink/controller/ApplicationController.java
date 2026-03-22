package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.ApplicationService;
import com.chargelink.chargelink.domain.Application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Tag(name = "application", description = "申请管理接口")
@RestController
@RequestMapping("/api")
public class ApplicationController {

    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);

    @Autowired
    private ApplicationService applicationService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有申请", description = "从数据库中获取所有申请数据")
    @GetMapping("/applications")
    public CommonResult<?> getAllApplications() {
        try {
            return CommonResult.success(applicationService.getAllApplications());
        } catch (Exception e) {
            log.error("获取申请列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取申请列表失败，请稍后重试");
        }
    }

    @Operation(summary = "根据ID获取申请", description = "根据申请ID获取详细信息")
    @GetMapping("/applications/{applicationId}")
    public CommonResult<?> getApplicationById(@PathVariable Long applicationId) {
        try {
            Application application = applicationService.getApplicationById(applicationId);
            return CommonResult.success(application);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取申请信息失败, applicationId: {}", applicationId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取申请信息失败");
        }
    }

    @Operation(summary = "根据运维人员ID获取申请", description = "根据运维人员ID获取该人员的所有申请")
    @GetMapping("/operation-staff/{staffId}/applications")
    public CommonResult<?> getApplicationsByStaffId(@PathVariable Long staffId) {
        try {
            return CommonResult.success(applicationService.getApplicationsByStaffId(staffId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据运维人员ID获取申请失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取运维人员申请失败");
        }
    }

    @Operation(summary = "根据工单ID获取申请", description = "根据工单ID获取相关申请")
    @GetMapping("/work-orders/{workOrderId}/applications")
    public CommonResult<?> getApplicationsByWorkOrderId(@PathVariable Long workOrderId) {
        try {
            return CommonResult.success(applicationService.getApplicationsByWorkOrderId(workOrderId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据工单ID获取申请失败, workOrderId: {}", workOrderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取工单相关申请失败");
        }
    }

    @Operation(summary = "根据状态获取申请", description = "根据状态获取申请列表")
    @GetMapping("/applications/status/{status}")
    public CommonResult<?> getApplicationsByStatus(@PathVariable String status) {
        try {
            return CommonResult.success(applicationService.getApplicationsByStatus(status));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据状态获取申请失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "根据状态获取申请失败");
        }
    }

    @Operation(summary = "根据时间范围获取申请", description = "根据开始时间和结束时间获取申请")
    @GetMapping("/applications/time-range")
    public CommonResult<?> getApplicationsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            return CommonResult.success(applicationService.getApplicationsByTimeRange(start, end));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据时间范围获取申请失败, startTime: {}, endTime: {}", startTime, endTime, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "根据时间范围获取申请失败");
        }
    }

    @Operation(summary = "根据关联工单状态获取申请", description = "根据是否关联工单获取申请列表")
    @GetMapping("/applications/related-work-order")
    public CommonResult<?> getApplicationsByRelatedWorkOrder(@RequestParam Boolean isRelatedWorkOrder) {
        try {
            return CommonResult.success(applicationService.getApplicationsByRelatedWorkOrder(isRelatedWorkOrder));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据关联工单状态获取申请失败, isRelatedWorkOrder: {}", isRelatedWorkOrder, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "根据关联工单状态获取申请失败");
        }
    }

    @Operation(summary = "统计运维人员申请数量", description = "根据运维人员ID统计申请数量")
    @GetMapping("/operation-staff/{staffId}/applications/count")
    public CommonResult<?> countApplicationsByStaffId(@PathVariable Long staffId) {
        try {
            int count = applicationService.countApplicationsByStaffId(staffId);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计运维人员申请数量失败, staffId: {}", staffId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "统计运维人员申请数量失败");
        }
    }

    @Operation(summary = "统计状态申请数量", description = "根据状态统计申请数量")
    @GetMapping("/applications/status/{status}/count")
    public CommonResult<?> countApplicationsByStatus(@PathVariable String status) {
        try {
            int count = applicationService.countApplicationsByStatus(status);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计状态申请数量失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "统计状态申请数量失败");
        }
    }

    @Operation(summary = "添加申请", description = "向数据库中添加一个新的申请")
    @PostMapping("/applications")
    public CommonResult<?> addApplication(@RequestBody Application application) {
        try {
            // 参数验证
            if (application.getStaffId() == null) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "运维人员ID不能为空");
            }
            if (application.getDescription() == null || application.getDescription().trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "申请描述不能为空");
            }
            if (application.getStatus() == null) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "申请状态不能为空");
            }
            if (application.getIsRelatedWorkOrder() == null) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "关联工单状态不能为空");
            }

            int result = applicationService.addApplication(application);
            if (result > 0) {
                log.info("申请添加成功, applicationId: {}", application.getApplicationId());
                return CommonResult.success("申请添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "申请添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加申请失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "添加申请失败: " + e.getMessage());
        }
    }

    @Operation(summary = "快速创建申请", description = "快速创建申请记录")
    @PostMapping("/applications/quick-create")
    public CommonResult<?> createApplication(
            @RequestParam Long staffId,
            @RequestParam String description,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isRelatedWorkOrder,
            @RequestParam(required = false) Long workOrderId) {
        try {
            boolean success = applicationService.createApplication(staffId, description, status, isRelatedWorkOrder, workOrderId);
            if (success) {
                return CommonResult.success("申请创建成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "申请创建失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("快速创建申请失败, staffId: {}, description: {}", staffId, description, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "快速创建申请失败");
        }
    }

    @Operation(summary = "更新申请信息", description = "根据申请ID更新详细信息")
    @PutMapping("/applications/{applicationId}")
    public CommonResult<?> updateApplication(@PathVariable Long applicationId, @RequestBody Application application) {
        try {
            // 验证申请是否存在
            Application existingApplication = applicationService.getApplicationById(applicationId);
            if (existingApplication == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "申请不存在，applicationId: " + applicationId);
            }

            application.setApplicationId(applicationId);
            int result = applicationService.updateApplication(application);
            if (result > 0) {
                log.info("申请更新成功, applicationId: {}", applicationId);
                return CommonResult.success("申请更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "申请更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新申请失败, applicationId: {}", applicationId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新申请失败");
        }
    }

    @Operation(summary = "更新申请状态", description = "根据申请ID更新申请状态")
    @PutMapping("/applications/{applicationId}/status")
    public CommonResult<?> updateApplicationStatus(@PathVariable Long applicationId, @RequestParam String status) {
        try {
            // 验证申请是否存在
            Application existingApplication = applicationService.getApplicationById(applicationId);
            if (existingApplication == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "申请不存在，applicationId: " + applicationId);
            }

            // 验证状态参数
            if (status == null || status.trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "状态参数不能为空");
            }

            int result = applicationService.updateApplicationStatus(applicationId, status);
            if (result > 0) {
                log.info("申请状态更新成功, applicationId: {}, status: {}", applicationId, status);
                return CommonResult.success("申请状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "申请状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新申请状态失败, applicationId: {}, status: {}", applicationId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新申请状态失败");
        }
    }

    @Operation(summary = "删除申请", description = "根据申请ID删除指定申请")
    @DeleteMapping("/applications/{applicationId}")
    public CommonResult<?> deleteApplication(@PathVariable Long applicationId) {
        try {
            // 验证申请是否存在
            Application existingApplication = applicationService.getApplicationById(applicationId);
            if (existingApplication == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "申请不存在，applicationId: " + applicationId);
            }

            int result = applicationService.deleteApplication(applicationId);
            if (result > 0) {
                log.info("申请删除成功, applicationId: {}", applicationId);
                return CommonResult.success("申请删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "申请删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除申请失败, applicationId: {}", applicationId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "删除申请失败");
        }
    }
}
