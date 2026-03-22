package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.Feedback;

public interface FeedbackService {

    List<Feedback> getAllFeedbacks();

    Feedback getFeedbackById(Long feedbackId);

    List<Feedback> getFeedbacksByUserId(Long userId);

    List<Feedback> getFeedbacksByType(String feedbackType);

    List<Feedback> getFeedbacksByStatus(String status);

    List<Feedback> getFeedbacksByOrder(Long rechargeOrderId, Long swapOrderId);

    /**
     * 根据订单编号查询反馈
     * @param orderNo 订单编号（支持C前缀充电订单和S前缀换电订单）
     * @return 反馈列表
     */
    List<Feedback> getFeedbacksByOrderNo(String orderNo);

    List<Feedback> getFeedbacksWithRating(BigDecimal minRating, BigDecimal maxRating);

    List<Feedback> getPendingFeedbacks();

    List<Feedback> getFeedbacksByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    int addFeedback(Feedback feedback);

    int updateFeedback(Feedback feedback);

    int deleteFeedback(Long feedbackId);
    
    int updateFeedbackStatus(Long feedbackId, String status);
    
    int updateAdminNotes(Long feedbackId, String adminNotes);
    
    int resolveFeedback(Long feedbackId, String adminNotes);
    
    int addUserFollowup(Long feedbackId, String followup);
    
    int countFeedbacksByStatus(String status);
    
    BigDecimal getAverageRating();
    
    List<Feedback> getFeedbacksWithImages();
    
    boolean submitFeedback(Long userId, String feedbackType, String title,
                          String description, String contactInfo, String imageUrls);

    boolean submitFeedback(Long userId, String feedbackType, String title,
                          String description, String contactInfo, String imageUrls, String orderNo);
    
    boolean submitRatingFeedback(Long userId, Long rechargeOrderId, Long swapOrderId,
                                BigDecimal rating, String comments);
    
    // 新增管理端需要的分页查询方法
    java.util.Map<String, Object> getFeedbacksByPage(int page, int size, String feedbackType,
                                                    String status, String startDate, String endDate);
    
    // 新增统计数据方法
    java.util.Map<String, Object> getFeedbackStatistics(String feedbackType, String status,
                                                     String startDate, String endDate);
    
    // 新增导出数据方法
    java.util.Map<String, Object> exportFeedbacks(String feedbackType, String status,
                                               String startDate, String endDate);

    /**
     * Excel导出用户反馈数据
     * @param feedbackType 反馈类型过滤条件
     * @param status 处理状态过滤条件
     * @param startDate 开始时间过滤条件
     * @param endDate 结束时间过滤条件
     * @return Excel文件的字节数组
     */
    byte[] exportFeedbacksToExcel(String feedbackType, String status, String startDate, String endDate);
    
    /**
     * 根据工单ID更新反馈状态为已解决
     * @param workOrderId 工单ID
     * @param adminNotes 管理员备注
     * @return 更新的记录数
     */
    int resolveFeedbackByWorkOrderId(Long workOrderId, String adminNotes);
}