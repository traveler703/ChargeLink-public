package com.chargelink.chargelink.mapper;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.chargelink.chargelink.domain.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FeedbackMapper {
    
    List<Feedback> getAllFeedbacks();
    
    Feedback getFeedbackById(Long feedbackId);
    
    List<Feedback> getFeedbacksByUserId(Long userId);
    
    List<Feedback> getFeedbacksByType(String feedbackType);
    
    List<Feedback> getFeedbacksByStatus(String status);
    
    List<Feedback> getFeedbacksByOrder(@Param("rechargeOrderId") Long rechargeOrderId, @Param("swapOrderId") Long swapOrderId);

    List<Feedback> getFeedbacksByOrderTitle(@Param("titlePattern") String titlePattern);

    /**
     * 根据订单编号查询反馈
     * @param orderNo 订单编号
     * @return 反馈列表
     */
    List<Feedback> getFeedbacksByOrderNo(@Param("orderNo") String orderNo);

    List<Feedback> getFeedbacksWithRating(@Param("minRating") BigDecimal minRating, @Param("maxRating") BigDecimal maxRating);
    
    List<Feedback> getPendingFeedbacks();
    
    List<Feedback> getFeedbacksByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    int addFeedback(Feedback feedback);
    
    int updateFeedback(Feedback feedback);
    
    int deleteFeedback(Long feedbackId);
    
    int updateFeedbackStatus(@Param("feedbackId") Long feedbackId, @Param("status") String status);
    
    int updateAdminNotes(@Param("feedbackId") Long feedbackId, @Param("adminNotes") String adminNotes);
    
    int resolveFeedback(@Param("feedbackId") Long feedbackId, @Param("adminNotes") String adminNotes);
    
    int addUserFollowup(@Param("feedbackId") Long feedbackId, @Param("followup") String followup);
    
    int countFeedbacksByStatus(String status);
    
    BigDecimal getAverageRating();
    
    List<Feedback> getFeedbacksWithImages();
    // 新增管理端需要的分页查询方法
    List<Feedback> getFeedbacksByPage(@Param("offset") int offset, @Param("limit") int limit,
                                     @Param("feedbackType") String feedbackType, @Param("status") String status,
                                     @Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // 新增条件统计方法
    int countFeedbacksByCondition(@Param("feedbackType") String feedbackType, @Param("status") String status,
                               @Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // 更新反馈的工单ID
    int updateWorkOrderId(@Param("feedbackId") Long feedbackId, @Param("workOrderId") Long workOrderId);
    
    /**
     * 根据工单ID更新反馈状态为已解决
     * @param workOrderId 工单ID
     * @param status 反馈状态
     * @param adminNotes 管理员备注
     * @return 更新的记录数
     */
    int updateFeedbackStatusByWorkOrderId(@Param("workOrderId") Long workOrderId, 
                                         @Param("status") String status, 
                                         @Param("adminNotes") String adminNotes);
}