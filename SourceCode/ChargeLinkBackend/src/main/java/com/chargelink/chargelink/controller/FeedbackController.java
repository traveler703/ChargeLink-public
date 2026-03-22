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
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Tag(name = "feedback", description = "用户反馈管理接口")
@RestController
@RequestMapping("/api")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Operation(summary = "获取所有用户反馈", description = "从数据库中获取所有用户反馈")
    @GetMapping("/feedbacks")
    public CommonResult<?> getAllFeedbacks() {
        try {
            return CommonResult.success(feedbackService.getAllFeedbacks());
        } catch (Exception e) {
            log.error("获取用户反馈列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "检查订单是否已有反馈", description = "根据订单编号检查是否已有反馈")
    @GetMapping("/feedbacks/check-by-order")
    public CommonResult<?> checkFeedbackByOrderNo(@RequestParam String orderNo) {
        try {
            List<Feedback> feedbacks = feedbackService.getFeedbacksByOrderNo(orderNo);
            boolean exists = feedbacks != null && !feedbacks.isEmpty();
            return CommonResult.success(exists);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("检查订单反馈失败, orderNo: {}", orderNo, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取用户反馈", description = "根据反馈ID获取详细信息")
    @GetMapping("/feedbacks/{feedbackId}")
    public CommonResult<?> getFeedbackById(@PathVariable Long feedbackId) {
        try {
            return CommonResult.success(feedbackService.getFeedbackById(feedbackId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户反馈失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取用户反馈失败");
        }
    }

    @Operation(summary = "根据用户ID获取反馈", description = "根据用户ID获取该用户的所有反馈")
    @GetMapping("/users/{userId}/feedbacks")
    public CommonResult<?> getFeedbacksByUserId(@PathVariable Long userId) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksByUserId(userId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据用户ID获取反馈失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据反馈类型获取反馈", description = "根据反馈类型获取反馈列表")
    @GetMapping("/feedbacks/type/{feedbackType}")
    public CommonResult<?> getFeedbacksByType(@PathVariable String feedbackType) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksByType(feedbackType));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据反馈类型获取反馈失败, feedbackType: {}", feedbackType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据处理状态获取反馈", description = "根据处理状态获取反馈列表")
    @GetMapping("/feedbacks/status/{status}")
    public CommonResult<?> getFeedbacksByStatus(@PathVariable String status) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksByStatus(status));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据处理状态获取反馈失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取待处理的反馈", description = "获取所有待处理的反馈列表")
    @GetMapping("/feedbacks/pending")
    public CommonResult<?> getPendingFeedbacks() {
        try {
            return CommonResult.success(feedbackService.getPendingFeedbacks());
        } catch (Exception e) {
            log.error("获取待处理反馈失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据订单获取反馈", description = "根据充电订单或换电订单获取反馈")
    @GetMapping("/feedbacks/order")
    public CommonResult<?> getFeedbacksByOrder(
            @RequestParam(required = false) Long rechargeOrderId,
            @RequestParam(required = false) Long swapOrderId) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksByOrder(rechargeOrderId, swapOrderId));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据订单获取反馈失败, rechargeOrderId: {}, swapOrderId: {}", rechargeOrderId, swapOrderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据订单编号获取反馈", description = "根据订单编号（支持C前缀充电订单和S前缀换电订单）获取反馈")
    @GetMapping("/feedbacks/order-no")
    public CommonResult<?> getFeedbacksByOrderNo(
            @RequestParam String orderNo) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksByOrderNo(orderNo));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据订单编号获取反馈失败, orderNo: {}", orderNo, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据评分范围获取反馈", description = "根据评分范围获取反馈列表")
    @GetMapping("/feedbacks/rating")
    public CommonResult<?> getFeedbacksWithRating(
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) BigDecimal maxRating) {
        try {
            return CommonResult.success(feedbackService.getFeedbacksWithRating(minRating, maxRating));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据评分范围获取反馈失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据时间范围获取反馈", description = "根据开始时间和结束时间获取反馈")
    @GetMapping("/feedbacks/time-range")
    public CommonResult<?> getFeedbacksByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, DATE_TIME_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endTime, DATE_TIME_FORMATTER);
            return CommonResult.success(feedbackService.getFeedbacksByTimeRange(start, end));
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("根据时间范围获取反馈失败, startTime: {}, endTime: {}", startTime, endTime, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取带图片的反馈", description = "获取所有带图片的反馈")
    @GetMapping("/feedbacks/with-images")
    public CommonResult<?> getFeedbacksWithImages() {
        try {
            return CommonResult.success(feedbackService.getFeedbacksWithImages());
        } catch (Exception e) {
            log.error("获取带图片的反馈失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "统计反馈数量", description = "根据状态统计反馈数量")
    @GetMapping("/feedbacks/count/{status}")
    public CommonResult<?> countFeedbacksByStatus(@PathVariable String status) {
        try {
            int count = feedbackService.countFeedbacksByStatus(status);
            return CommonResult.success(count);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("统计反馈数量失败, status: {}", status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取平均评分", description = "获取所有评分的平均值")
    @GetMapping("/feedbacks/average-rating")
    public CommonResult<?> getAverageRating() {
        try {
            BigDecimal averageRating = feedbackService.getAverageRating();
            return CommonResult.success(averageRating);
        } catch (Exception e) {
            log.error("获取平均评分失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "提交用户反馈", description = "用户提交反馈信息")
    @PostMapping("/feedbacks/submit")
    public CommonResult<?> submitFeedback(
            @RequestParam Long userId,
            @RequestParam String feedbackType,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) String contactInfo,
            @RequestParam(required = false) String imageUrls,
            @RequestParam(required = false) String orderNo) {
        try {
            boolean success = feedbackService.submitFeedback(userId, feedbackType, title, description, contactInfo, imageUrls, orderNo);
            if (success) {
                return CommonResult.success("反馈提交成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "反馈提交失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("提交用户反馈失败, userId: {}, feedbackType: {}", userId, feedbackType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "提交评分反馈", description = "用户提交服务评分")
    @PostMapping("/feedbacks/submit-rating")
    public CommonResult<?> submitRatingFeedback(
            @RequestParam Long userId,
            @RequestParam BigDecimal rating,
            @RequestParam(required = false) Long rechargeOrderId,
            @RequestParam(required = false) Long swapOrderId,
            @RequestParam(required = false) String comments) {
        try {
            boolean success = feedbackService.submitRatingFeedback(userId, rechargeOrderId, swapOrderId, rating, comments);
            if (success) {
                return CommonResult.success("评分提交成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "评分提交失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("提交评分反馈失败, userId: {}, rating: {}", userId, rating, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加用户反馈", description = "向数据库中添加一个新的用户反馈")
    @PostMapping("/feedbacks")
    public CommonResult<?> addFeedback(@RequestBody Feedback feedback) {
        try {
            int result = feedbackService.addFeedback(feedback);
            if (result > 0) {
                return CommonResult.success("用户反馈添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户反馈添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加用户反馈失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新用户反馈", description = "根据反馈ID更新详细信息")
    @PutMapping("/feedbacks/{feedbackId}")
    public CommonResult<?> updateFeedback(@PathVariable Long feedbackId, @RequestBody Feedback feedback) {
        try {
            feedback.setFeedbackId(feedbackId);
            int result = feedbackService.updateFeedback(feedback);
            if (result > 0) {
                return CommonResult.success("用户反馈更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户反馈更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新用户反馈失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新反馈状态", description = "根据反馈ID更新处理状态")
    @PutMapping("/feedbacks/{feedbackId}/status")
    public CommonResult<?> updateFeedbackStatus(@PathVariable Long feedbackId,
                                                @RequestParam(required = false) String status,
                                                @RequestBody(required = false) java.util.Map<String, String> requestBody) {
        try {
            // 优先从request parameter获取status，如果没有则从request body获取
            if (status == null && requestBody != null && requestBody.containsKey("status")) {
                status = requestBody.get("status");
            }
            if (status == null) {
                throw new IllegalArgumentException("状态参数不能为空");
            }

            int result = feedbackService.updateFeedbackStatus(feedbackId, status);
            if (result > 0) {
                return CommonResult.success("反馈状态更新成功");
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
            log.error("更新反馈状态失败, feedbackId: {}, status: {}", feedbackId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新管理员备注", description = "根据反馈ID更新管理员备注")
    @PutMapping("/feedbacks/{feedbackId}/admin-notes")
    public CommonResult<?> updateAdminNotes(@PathVariable Long feedbackId, @RequestParam String adminNotes) {
        try {
            int result = feedbackService.updateAdminNotes(feedbackId, adminNotes);
            if (result > 0) {
                return CommonResult.success("管理员备注更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "管理员备注更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新管理员备注失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "解决反馈", description = "标记反馈为已解决状态")
    @PutMapping("/feedbacks/{feedbackId}/resolve")
    public CommonResult<?> resolveFeedback(
            @PathVariable Long feedbackId,
            @RequestParam(required = false) String adminNotes) {
        try {
            int result = feedbackService.resolveFeedback(feedbackId, adminNotes != null ? adminNotes : "问题已解决");
            if (result > 0) {
                return CommonResult.success("反馈已标记为已解决");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "反馈解决失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("解决反馈失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "添加用户跟进", description = "为用户反馈添加跟进内容")
    @PutMapping("/feedbacks/{feedbackId}/followup")
    public CommonResult<?> addUserFollowup(@PathVariable Long feedbackId, @RequestParam String followup) {
        try {
            int result = feedbackService.addUserFollowup(feedbackId, followup);
            if (result > 0) {
                return CommonResult.success("用户跟进添加成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户跟进添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加用户跟进失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "删除用户反馈", description = "根据反馈ID删除指定反馈")
    @DeleteMapping("/feedbacks/{feedbackId}")
    public CommonResult<?> deleteFeedback(@PathVariable Long feedbackId) {
        try {
            int result = feedbackService.deleteFeedback(feedbackId);
            if (result > 0) {
                return CommonResult.success("用户反馈删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "用户反馈删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除用户反馈失败, feedbackId: {}", feedbackId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "分页获取反馈列表", description = "根据条件分页获取反馈列表")
    @GetMapping("/feedbacks/page")
    public CommonResult<?> getFeedbacksByPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            java.util.Map<String, Object> result = feedbackService.getFeedbacksByPage(page, size, feedbackType, status, startDate, endDate);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("分页获取反馈列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "获取反馈统计数据", description = "根据条件获取反馈统计数据")
    @GetMapping("/feedbacks/statistics")
    public CommonResult<?> getFeedbackStatistics(
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            java.util.Map<String, Object> statistics = feedbackService.getFeedbackStatistics(feedbackType, status, startDate, endDate);
            return CommonResult.success(statistics);
        } catch (Exception e) {
            log.error("获取反馈统计数据失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "Excel导出用户反馈数据", description = "根据条件导出用户反馈数据为Excel文件")
    @GetMapping("/feedbacks/export")
    public ResponseEntity<byte[]> exportFeedbacks(
            @RequestParam(required = false) String feedbackType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            log.info("导出用户反馈数据, feedbackType: {}, status: {}, startDate: {}, endDate: {}", feedbackType, status, startDate, endDate);
            byte[] excelData = feedbackService.exportFeedbacksToExcel(feedbackType, status, startDate, endDate);

            String fileName = "用户反馈数据_" + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            // 对文件名进行URL编码以支持中文
            String encodedFileName = java.net.URLEncoder.encode(fileName, java.nio.charset.StandardCharsets.UTF_8);

            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName)
                    .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .body(excelData);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("导出用户反馈数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "批量更新反馈状态", description = "批量更新多个反馈的状态")
    @PutMapping("/feedbacks/batch-status")
    public CommonResult<?> batchUpdateFeedbackStatus(@RequestBody java.util.Map<String, Object> requestData) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<Object> idsRaw = (java.util.List<Object>) requestData.get("ids");
            java.util.List<Long> ids = new java.util.ArrayList<>();
            for (Object id : idsRaw) {
                if (id instanceof Integer) {
                    ids.add(((Integer) id).longValue());
                } else if (id instanceof Long) {
                    ids.add((Long) id);
                } else {
                    throw new IllegalArgumentException("Invalid ID type: " + id.getClass().getSimpleName());
                }
            }
            String status = (String) requestData.get("status");
            String reply = (String) requestData.get("reply");
            
            if (ids == null || ids.isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "反馈ID列表不能为空");
            }
            if (status == null || status.trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "状态不能为空");
            }
            
            int affectedCount = 0;
            for (Long id : ids) {
                // 如果有回复内容，先更新回复
                if (reply != null && !reply.trim().isEmpty()) {
                    feedbackService.updateAdminNotes(id, reply);
                }
                // 更新状态
                int result = feedbackService.updateFeedbackStatus(id, status);
                if (result > 0) {
                    affectedCount++;
                }
            }
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("affectedCount", affectedCount);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("批量更新反馈状态失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "批量删除反馈", description = "批量删除多个反馈")
    @DeleteMapping("/feedbacks/batch")
    public CommonResult<?> batchDeleteFeedbacks(@RequestBody java.util.Map<String, Object> requestData) {
        try {
            @SuppressWarnings("unchecked")
            java.util.List<Object> idsRaw = (java.util.List<Object>) requestData.get("ids");
            java.util.List<Long> ids = new java.util.ArrayList<>();
            for (Object id : idsRaw) {
                if (id instanceof Integer) {
                    ids.add(((Integer) id).longValue());
                } else if (id instanceof Long) {
                    ids.add((Long) id);
                } else {
                    throw new IllegalArgumentException("Invalid ID type: " + id.getClass().getSimpleName());
                }
            }
            
            if (ids == null || ids.isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "反馈ID列表不能为空");
            }
            
            int affectedCount = 0;
            for (Long id : ids) {
                int result = feedbackService.deleteFeedback(id);
                if (result > 0) {
                    affectedCount++;
                }
            }
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("affectedCount", affectedCount);
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("批量删除反馈失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}