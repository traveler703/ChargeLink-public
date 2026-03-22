package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.FeedbackService;
import com.chargelink.chargelink.domain.Feedback;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Tag(name = "work-management", description = "工作管理接口")
@RestController
@RequestMapping("/work-management")
public class WorkManagementController {

    @Autowired
    private FeedbackService feedbackService;

    @Operation(summary = "分页获取反馈列表", description = "从数据库中分页获取反馈列表")
    @GetMapping("/feedbacks/page")
    public CommonResult<?> getFeedbacksByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 调用FeedbackService获取分页数据
            // 这里需要根据实际业务逻辑实现分页查询
            Map<String, Object> result = feedbackService.getFeedbacksByPage(page, size, feedbackType, status, startDate, endDate);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("获取反馈分页数据失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取反馈详情", description = "根据反馈ID获取详细信息")
    @GetMapping("/feedbacks/{id}")
    public CommonResult<?> getFeedbackDetail(@PathVariable Long id) {
        try {
            Feedback feedback = feedbackService.getFeedbackById(id);
            return CommonResult.success(feedback);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取反馈详情失败, id: {}", id, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取反馈详情失败");
        }
    }

    @Operation(summary = "更新反馈状态", description = "根据反馈ID更新处理状态")
    @PutMapping("/feedbacks/{id}/status")
    public CommonResult<?> updateFeedbackStatus(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        try {
            String status = (String) data.get("status");
            String reply = (String) data.get("reply");
            
            int result = feedbackService.updateFeedbackStatus(id, status);
            
            // 如果有回复内容，同时更新回复
            if (reply != null && !reply.trim().isEmpty()) {
                feedbackService.updateAdminNotes(id, reply);
            }
            
            if (result > 0) {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("affectedCount", 1);
                return CommonResult.success("反馈状态更新成功", responseData);
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "反馈状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新反馈状态失败, id: {}, data: {}", id, data, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "批量更新反馈状态", description = "批量更新反馈状态")
    @PutMapping("/feedbacks/batch-status")
    public CommonResult<?> batchUpdateFeedbackStatus(@RequestBody Map<String, Object> data) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<Long> ids = (java.util.List<Long>) data.get("ids");
            String status = (String) data.get("status");
            String reply = (String) data.get("reply");
            
            int affectedCount = 0;
            for (Long id : ids) {
                int result = feedbackService.updateFeedbackStatus(id, status);
                if (result > 0) {
                    affectedCount++;
                    
                    // 如果有回复内容，同时更新回复
                    if (reply != null && !reply.trim().isEmpty()) {
                        feedbackService.updateAdminNotes(id, reply);
                    }
                }
            }
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("affectedCount", affectedCount);
            return CommonResult.success("批量更新反馈状态成功", responseData);
        } catch (Exception e) {
            log.error("批量更新反馈状态失败, data: {}", data, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除反馈", description = "根据反馈ID删除指定反馈")
    @DeleteMapping("/feedbacks/{id}")
    public CommonResult<?> deleteFeedback(@PathVariable Long id) {
        try {
            int result = feedbackService.deleteFeedback(id);
            if (result > 0) {
                return CommonResult.success("反馈删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "反馈删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除反馈失败, id: {}", id, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "批量删除反馈", description = "批量删除反馈")
    @DeleteMapping("/feedbacks/batch")
    public CommonResult<?> batchDeleteFeedbacks(@RequestBody Map<String, java.util.List<Long>> data) {
        try {
            java.util.List<Long> ids = data.get("ids");
            int affectedCount = 0;
            
            for (Long id : ids) {
                int result = feedbackService.deleteFeedback(id);
                if (result > 0) {
                    affectedCount++;
                }
            }
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("affectedCount", affectedCount);
            return CommonResult.success("批量删除反馈成功", responseData);
        } catch (Exception e) {
            log.error("批量删除反馈失败, data: {}", data, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取反馈统计数据", description = "根据条件统计反馈数据")
    @GetMapping("/feedbacks/statistics")
    public CommonResult<?> getFeedbackStatistics(
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 获取统计数据
            Map<String, Object> statistics = feedbackService.getFeedbackStatistics(feedbackType, status, startDate, endDate);
            return CommonResult.success(statistics);
        } catch (Exception e) {
            log.error("获取反馈统计数据失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "导出反馈数据", description = "导出反馈数据到Excel")
    @GetMapping("/feedbacks/export")
    public CommonResult<?> exportFeedbacks(
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            // 这里应该实现Excel导出逻辑
            // 返回文件流或下载链接
            Map<String, Object> exportData = feedbackService.exportFeedbacks(feedbackType, status, startDate, endDate);
            return CommonResult.success("导出成功", exportData);
        } catch (Exception e) {
            log.error("导出反馈数据失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}