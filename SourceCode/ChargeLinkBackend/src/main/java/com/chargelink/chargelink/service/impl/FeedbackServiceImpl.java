package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.Feedback;
import com.chargelink.chargelink.domain.User;
import com.chargelink.chargelink.domain.WorkOrder;
import com.chargelink.chargelink.domain.RechargeOrder;
import com.chargelink.chargelink.domain.SwapOrder;
import com.chargelink.chargelink.mapper.FeedbackMapper;
import com.chargelink.chargelink.mapper.UserMapper;
import com.chargelink.chargelink.mapper.RechargeOrderMapper;
import com.chargelink.chargelink.mapper.SwapOrderMapper;
import com.chargelink.chargelink.mapper.WorkOrderMapper;
import com.chargelink.chargelink.mapper.ChargingPileMapper;
import com.chargelink.chargelink.mapper.BatterySwapCabinetMapper;
import com.chargelink.chargelink.mapper.BatteryMapper;
import com.chargelink.chargelink.mapper.SlotMapper;
import com.chargelink.chargelink.mapper.BatteryStorageRecordMapper;
import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.domain.BatterySwapCabinet;
import com.chargelink.chargelink.domain.Battery;
import com.chargelink.chargelink.domain.Slot;
import com.chargelink.chargelink.domain.BatteryStorageRecord;
import java.util.List;
import com.chargelink.chargelink.service.FeedbackService;
import com.chargelink.chargelink.service.WorkOrderService;

@Slf4j
@Service
public class FeedbackServiceImpl implements FeedbackService {
    
    @Autowired
    private FeedbackMapper feedbackMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private RechargeOrderMapper rechargeOrderMapper;

    @Autowired
    private SwapOrderMapper swapOrderMapper;
    
    @Autowired
    private ChargingPileMapper chargingPileMapper;
    
    @Autowired
    private BatterySwapCabinetMapper batterySwapCabinetMapper;
    
    @Autowired
    private BatteryMapper batteryMapper;
    
    @Autowired
    private SlotMapper slotMapper;
    
    @Autowired
    private BatteryStorageRecordMapper batteryStorageRecordMapper;

    @Override
    public List<Feedback> getAllFeedbacks() {
        try {
            log.info("获取所有用户反馈");
            return feedbackMapper.getAllFeedbacks();
        } catch (Exception e) {
            log.error("获取用户反馈列表失败", e);
            throw new RuntimeException("获取用户反馈列表失败: " + e.getMessage());
        }
    }

    @Override
    public Feedback getFeedbackById(Long feedbackId) {
        try {
            log.info("根据ID获取用户反馈, feedbackId: {}", feedbackId);
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            
            Feedback feedback = feedbackMapper.getFeedbackById(feedbackId);
            if (feedback == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            return feedback;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户反馈失败, feedbackId: {}", feedbackId, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByUserId(Long userId) {
        try {
            log.info("根据用户ID获取反馈, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            return feedbackMapper.getFeedbacksByUserId(userId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据用户ID获取反馈失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByType(String feedbackType) {
        try {
            log.info("根据反馈类型获取反馈, feedbackType: {}", feedbackType);
            if (feedbackType == null || feedbackType.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈类型不能为空");
            }
            
            return feedbackMapper.getFeedbacksByType(feedbackType);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据反馈类型获取反馈失败, feedbackType: {}", feedbackType, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByStatus(String status) {
        try {
            log.info("根据处理状态获取反馈, status: {}", status);
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("处理状态不能为空");
            }
            
            return feedbackMapper.getFeedbacksByStatus(status);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据处理状态获取反馈失败, status: {}", status, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByOrder(Long rechargeOrderId, Long swapOrderId) {
        try {
            log.info("根据订单获取反馈, rechargeOrderId: {}, swapOrderId: {}", rechargeOrderId, swapOrderId);

            if (rechargeOrderId == null && swapOrderId == null) {
                throw new IllegalArgumentException("至少需要提供一个订单ID");
            }

            // 构建标题模式来查询反馈记录
            if (rechargeOrderId != null) {
                String titlePattern = "订单反馈 - " + rechargeOrderId;
                log.info("使用标题模式查询反馈: {}", titlePattern);
                return feedbackMapper.getFeedbacksByOrderTitle(titlePattern);
            }

            // 如果是换电订单，仍然使用原有的查询方式
            return feedbackMapper.getFeedbacksByOrder(rechargeOrderId, swapOrderId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据订单获取反馈失败, rechargeOrderId: {}, swapOrderId: {}", rechargeOrderId, swapOrderId, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByOrderNo(String orderNo) {
        try {
            log.info("根据订单编号获取反馈, orderNo: {}", orderNo);

            if (orderNo == null || orderNo.trim().isEmpty()) {
                throw new IllegalArgumentException("订单编号不能为空");
            }

            // 直接根据order_no字段查询
            return feedbackMapper.getFeedbacksByOrderNo(orderNo);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据订单编号获取反馈失败, orderNo: {}", orderNo, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksWithRating(BigDecimal minRating, BigDecimal maxRating) {
        try {
            log.info("根据评分范围获取反馈, minRating: {}, maxRating: {}", minRating, maxRating);
            
            if (minRating != null && (minRating.compareTo(BigDecimal.ZERO) < 0 || minRating.compareTo(new BigDecimal("5")) > 0)) {
                throw new IllegalArgumentException("最小评分必须在0-5之间");
            }
            if (maxRating != null && (maxRating.compareTo(BigDecimal.ZERO) < 0 || maxRating.compareTo(new BigDecimal("5")) > 0)) {
                throw new IllegalArgumentException("最大评分必须在0-5之间");
            }
            if (minRating != null && maxRating != null && minRating.compareTo(maxRating) > 0) {
                throw new IllegalArgumentException("最小评分不能大于最大评分");
            }
            
            return feedbackMapper.getFeedbacksWithRating(minRating, maxRating);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据评分范围获取反馈失败", e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getPendingFeedbacks() {
        try {
            log.info("获取待处理的反馈");
            return feedbackMapper.getPendingFeedbacks();
        } catch (Exception e) {
            log.error("获取待处理反馈失败", e);
            throw new RuntimeException("获取待处理反馈失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取反馈, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return feedbackMapper.getFeedbacksByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取反馈失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addFeedback(Feedback feedback) {
        try {
            log.info("添加用户反馈, userId: {}, title: {}", feedback.getUserId(), feedback.getTitle());
            
            // 参数验证
            validateFeedback(feedback);
            
            // 验证用户是否存在
            if (feedback.getUserId() != null && userMapper.getUserById(feedback.getUserId()) == null) {
                throw new RuntimeException("用户不存在，userId: " + feedback.getUserId());
            }
            
            // 设置用户姓名
            if (feedback.getUserId() != null) {
                User user = userMapper.getUserById(feedback.getUserId());
                if (user != null) {
                    feedback.setUserName(user.getRealName() != null ? user.getRealName() : user.getNickname());
                }
            }
            
            // 设置默认值
            if (feedback.getStatus() == null) {
                feedback.setStatus("processing");
            }
            if (feedback.getUserRating() != null) {
                // 验证评分范围
                if (feedback.getUserRating().compareTo(BigDecimal.ZERO) < 0 || 
                    feedback.getUserRating().compareTo(new BigDecimal("5")) > 0) {
                    throw new IllegalArgumentException("用户评分必须在0-5之间");
                }
            }
            
            int result = feedbackMapper.addFeedback(feedback);
            log.info("用户反馈添加成功, feedbackId: {}", feedback.getFeedbackId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("反馈参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加用户反馈失败: {}", feedback, e);
            throw new RuntimeException("添加用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateFeedback(Feedback feedback) {
        try {
            log.info("更新用户反馈, feedbackId: {}", feedback.getFeedbackId());
            
            // 参数验证
            validateFeedback(feedback);
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedback.getFeedbackId());
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedback.getFeedbackId());
            }
            
            // 验证用户是否存在
            if (feedback.getUserId() != null && userMapper.getUserById(feedback.getUserId()) == null) {
                throw new RuntimeException("用户不存在，userId: " + feedback.getUserId());
            }
            
            // 验证评分范围
            if (feedback.getUserRating() != null && 
                (feedback.getUserRating().compareTo(BigDecimal.ZERO) < 0 || 
                 feedback.getUserRating().compareTo(new BigDecimal("5")) > 0)) {
                throw new IllegalArgumentException("用户评分必须在0-5之间");
            }
            
            int result = feedbackMapper.updateFeedback(feedback);
            log.info("用户反馈更新成功, feedbackId: {}", feedback.getFeedbackId());
            return result;
        } catch (Exception e) {
            log.error("更新用户反馈失败, feedbackId: {}", feedback.getFeedbackId(), e);
            throw new RuntimeException("更新用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteFeedback(Long feedbackId) {
        try {
            log.info("删除用户反馈, feedbackId: {}", feedbackId);
            
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedbackId);
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            
            int result = feedbackMapper.deleteFeedback(feedbackId);
            log.info("用户反馈删除成功, feedbackId: {}", feedbackId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除用户反馈失败, feedbackId: {}", feedbackId, e);
            throw new RuntimeException("删除用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateFeedbackStatus(Long feedbackId, String status) {
        try {
            log.info("更新反馈状态, feedbackId: {}, status: {}", feedbackId, status);
            
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }

            // 禁止手动将状态设为processing，因为反馈创建时自动为processing状态
            if ("processing".equals(status)) {
                throw new IllegalArgumentException("禁止手动将状态设为processing，反馈创建时自动为processing状态");
            }
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedbackId);
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            
            int result = feedbackMapper.updateFeedbackStatus(feedbackId, status);
            log.info("反馈状态更新成功, feedbackId: {}, status: {}", feedbackId, status);
            return result;
        } catch (Exception e) {
            log.error("更新反馈状态失败, feedbackId: {}, status: {}", feedbackId, status, e);
            throw new RuntimeException("更新反馈状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateAdminNotes(Long feedbackId, String adminNotes) {
        try {
            log.info("更新管理员备注, feedbackId: {}", feedbackId);
            
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            if (adminNotes == null || adminNotes.trim().isEmpty()) {
                throw new IllegalArgumentException("管理员备注不能为空");
            }
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedbackId);
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            
            int result = feedbackMapper.updateAdminNotes(feedbackId, adminNotes);
            log.info("管理员备注更新成功, feedbackId: {}", feedbackId);
            return result;
        } catch (Exception e) {
            log.error("更新管理员备注失败, feedbackId: {}", feedbackId, e);
            throw new RuntimeException("更新管理员备注失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int resolveFeedback(Long feedbackId, String adminNotes) {
        try {
            log.info("解决用户反馈, feedbackId: {}", feedbackId);
            
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedbackId);
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            
            // 检查是否已经是已解决状态
            if ("resolved".equals(existing.getStatus())) {
                throw new RuntimeException("反馈已经是已解决状态");
            }
            
            int result = feedbackMapper.resolveFeedback(feedbackId, adminNotes);
            log.info("用户反馈解决成功, feedbackId: {}", feedbackId);
            return result;
        } catch (Exception e) {
            log.error("解决用户反馈失败, feedbackId: {}", feedbackId, e);
            throw new RuntimeException("解决用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addUserFollowup(Long feedbackId, String followup) {
        try {
            log.info("添加用户跟进, feedbackId: {}", feedbackId);
            
            if (feedbackId == null || feedbackId <= 0) {
                throw new IllegalArgumentException("反馈ID不能为空或小于等于0");
            }
            if (followup == null || followup.trim().isEmpty()) {
                throw new IllegalArgumentException("跟进内容不能为空");
            }
            
            // 验证反馈是否存在
            Feedback existing = feedbackMapper.getFeedbackById(feedbackId);
            if (existing == null) {
                throw new RuntimeException("用户反馈不存在，feedbackId: " + feedbackId);
            }
            
            int result = feedbackMapper.addUserFollowup(feedbackId, followup);
            log.info("用户跟进添加成功, feedbackId: {}", feedbackId);
            return result;
        } catch (Exception e) {
            log.error("添加用户跟进失败, feedbackId: {}", feedbackId, e);
            throw new RuntimeException("添加用户跟进失败: " + e.getMessage());
        }
    }

    @Override
    public int countFeedbacksByStatus(String status) {
        try {
            log.info("统计反馈数量, status: {}", status);
            
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            return feedbackMapper.countFeedbacksByStatus(status);
        } catch (Exception e) {
            log.error("统计反馈数量失败, status: {}", status, e);
            throw new RuntimeException("统计反馈数量失败: " + e.getMessage());
        }
    }

    @Override
    public BigDecimal getAverageRating() {
        try {
            log.info("获取平均评分");
            BigDecimal averageRating = feedbackMapper.getAverageRating();
            return averageRating != null ? averageRating : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("获取平均评分失败", e);
            throw new RuntimeException("获取平均评分失败: " + e.getMessage());
        }
    }

    @Override
    public List<Feedback> getFeedbacksWithImages() {
        try {
            log.info("获取带图片的反馈");
            return feedbackMapper.getFeedbacksWithImages();
        } catch (Exception e) {
            log.error("获取带图片的反馈失败", e);
            throw new RuntimeException("获取带图片的反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean submitFeedback(Long userId, String feedbackType, String title, 
                                 String description, String contactInfo, String imageUrls) {
        try {
            log.info("提交用户反馈, userId: {}, feedbackType: {}, title: {}", userId, feedbackType, title);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (feedbackType == null || feedbackType.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈类型不能为空");
            }
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈标题不能为空");
            }
            if (description == null || description.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈描述不能为空");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            Feedback feedback = new Feedback();
            feedback.setUserId(userId);
            feedback.setFeedbackType(feedbackType);
            feedback.setTitle(title);
            feedback.setDescription(description);
            feedback.setContactInfo(contactInfo);
            feedback.setImageUrls(imageUrls);
            // 如果没有提供 orderNo，设置为空字符串，避免数据库约束错误
            feedback.setOrderNo("");
            feedback.setStatus("processing");
            
            int result = feedbackMapper.addFeedback(feedback);
            boolean success = result > 0;
            
            // 如果反馈提交成功，自动生成工单
            if (success) {
                log.info("用户反馈提交成功, feedbackId: {}, 开始自动生成工单", feedback.getFeedbackId());
                createWorkOrderFromFeedback(feedback);
            } else {
                log.error("用户反馈提交失败, userId: {}", userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("提交用户反馈失败, userId: {}, feedbackType: {}", userId, feedbackType, e);
            throw new RuntimeException("提交用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean submitFeedback(Long userId, String feedbackType, String title,
                                 String description, String contactInfo, String imageUrls, String orderNo) {
        try {
            log.info("提交用户反馈, userId: {}, feedbackType: {}, title: {}, orderNo: {}", userId, feedbackType, title, orderNo);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (feedbackType == null || feedbackType.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈类型不能为空");
            }
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈标题不能为空");
            }
            if (description == null || description.trim().isEmpty()) {
                throw new IllegalArgumentException("反馈描述不能为空");
            }

            // 验证联系电话（可选，但如果提供应该是有效的手机号格式）
            if (contactInfo != null && !contactInfo.trim().isEmpty()) {
                if (!isValidPhoneNumber(contactInfo.trim())) {
                    throw new IllegalArgumentException("联系电话格式不正确，请输入有效的手机号码");
                }
            }

            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }

            Feedback feedback = new Feedback();
            feedback.setUserId(userId);
            feedback.setFeedbackType(feedbackType);
            feedback.setTitle(title);
            feedback.setDescription(description);
            feedback.setContactInfo(contactInfo);
            feedback.setImageUrls(imageUrls);
            // 如果 orderNo 为 null，设置为空字符串，避免数据库约束错误
            feedback.setOrderNo(orderNo != null ? orderNo : "");
            feedback.setStatus("processing");

            // 如果有订单编号，尝试获取设备ID和stationId
            if (orderNo != null && !orderNo.trim().isEmpty()) {
                try {
                    Long stationId = getStationIdFromOrderNo(orderNo);
                    if (stationId != null) {
                        feedback.setStationId(stationId);
                        log.info("从订单获取到stationId: orderNo = {}, stationId = {}", orderNo, stationId);
                    }
                } catch (Exception e) {
                    log.warn("根据订单编号获取stationId失败，但不影响反馈提交: orderNo = {}", orderNo, e);
                }
            }

            int result = feedbackMapper.addFeedback(feedback);
            boolean success = result > 0;

            // 如果反馈提交成功，自动生成工单
            if (success) {
                log.info("用户反馈提交成功, feedbackId: {}, 开始自动生成工单", feedback.getFeedbackId());
                createWorkOrderFromFeedback(feedback);
            } else {
                log.error("用户反馈提交失败, userId: {}", userId);
            }

            return success;
        } catch (Exception e) {
            log.error("提交用户反馈失败, userId: {}, feedbackType: {}, orderNo: {}", userId, feedbackType, orderNo, e);
            throw new RuntimeException("提交用户反馈失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean submitRatingFeedback(Long userId, Long rechargeOrderId, Long swapOrderId, 
                                      BigDecimal rating, String comments) {
        try {
            log.info("提交评分反馈, userId: {}, rating: {}", userId, rating);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (rating == null) {
                throw new IllegalArgumentException("评分不能为空");
            }
            if (rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(new BigDecimal("5")) > 0) {
                throw new IllegalArgumentException("评分必须在0-5之间");
            }
            
            // 验证用户是否存在
            if (userMapper.getUserById(userId) == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            Feedback feedback = new Feedback();
            feedback.setUserId(userId);
            feedback.setRechargeOrderId(rechargeOrderId);
            feedback.setSwapOrderId(swapOrderId);
            feedback.setFeedbackType("rating");
            feedback.setTitle("服务评分");
            feedback.setDescription(comments != null ? comments : "用户对服务进行了评分");
            feedback.setUserRating(rating);
            feedback.setStatus("resolved"); // 评分反馈自动标记为已解决
            
            int result = feedbackMapper.addFeedback(feedback);
            boolean success = result > 0;
            
            if (success) {
                log.info("评分反馈提交成功, feedbackId: {}", feedback.getFeedbackId());
            } else {
                log.error("评分反馈提交失败, userId: {}", userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("提交评分反馈失败, userId: {}, rating: {}", userId, rating, e);
            throw new RuntimeException("提交评分反馈失败: " + e.getMessage());
        }
    }

    /**
     * 验证反馈参数
     */
    private void validateFeedback(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("反馈信息不能为空");
        }
        if (feedback.getUserId() == null || feedback.getUserId() <= 0) {
            throw new IllegalArgumentException("用户ID不能为空或小于等于0");
        }
        if (feedback.getFeedbackType() == null || feedback.getFeedbackType().trim().isEmpty()) {
            throw new IllegalArgumentException("反馈类型不能为空");
        }
        if (feedback.getTitle() == null || feedback.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("反馈标题不能为空");
        }
        if (feedback.getDescription() == null || feedback.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("反馈描述不能为空");
        }
    }
    
    /**
     * 根据反馈自动生成工单
     */
    private void createWorkOrderFromFeedback(Feedback feedback) {
        try {
            WorkOrder workOrder = new WorkOrder();
            
            // 设置工单基本信息
            workOrder.setTitle("用户反馈处理：" + feedback.getTitle());
            workOrder.setDescription(feedback.getDescription());
            workOrder.setOrderType(determineOrderType(feedback.getFeedbackType()));
            workOrder.setStatus("pending");
            workOrder.setAdminId(1L); // 默认分配给系统管理员
            
            // 设置截止时间为24小时后
            workOrder.setDeadline(LocalDateTime.now().plusHours(24));
            
            // 优先使用反馈中已有的stationId（避免重复查询）
            if (feedback.getStationId() != null) {
                workOrder.setStationId(feedback.getStationId());
                log.info("从反馈中获取stationId并设置到工单: stationId = {}", feedback.getStationId());
            }
            
            // 如果反馈包含订单编号，优先使用订单编号设置设备信息
            if (feedback.getOrderNo() != null && !feedback.getOrderNo().trim().isEmpty()) {
                setDeviceInfoFromOrderNo(workOrder, feedback.getOrderNo());
                // 如果反馈中没有stationId，setDeviceInfoFromOrderNo会尝试获取
                if (workOrder.getStationId() == null) {
                    Long stationId = getStationIdFromOrderNo(feedback.getOrderNo());
                    if (stationId != null) {
                        workOrder.setStationId(stationId);
                        log.info("从订单编号获取stationId并设置到工单: orderNo = {}, stationId = {}", feedback.getOrderNo(), stationId);
                    }
                }
            } else {
                // 兼容旧逻辑：如果没有订单编号，使用旧的订单ID方式
                if (feedback.getRechargeOrderId() != null) {
                    setDeviceInfoFromRechargeOrder(workOrder, feedback.getRechargeOrderId());
                } else if (feedback.getSwapOrderId() != null) {
                    setDeviceInfoFromSwapOrder(workOrder, feedback.getSwapOrderId());
                }
            }
            
            // 检查是否已存在相同设备的未完成工单
            if (workOrder.getDeviceId() != null && workOrder.getDeviceType() != null) {
                if (hasExistingWorkOrder(workOrder.getDeviceId(), workOrder.getDeviceType())) {
                    log.info("检测到相同设备的工单已存在，跳过工单创建, feedbackId: {}, deviceId: {}, deviceType: {}",
                            feedback.getFeedbackId(), workOrder.getDeviceId(), workOrder.getDeviceType());
                    return;
                }
            }

            // 调用工单服务创建工单
            workOrderService.create(workOrder);
            
            // 更新反馈的工单ID
            if (workOrder.getWorkOrderId() != null) {
                feedbackMapper.updateWorkOrderId(feedback.getFeedbackId(), workOrder.getWorkOrderId());
                log.info("已更新反馈的工单ID, feedbackId: {}, workOrderId: {}", 
                        feedback.getFeedbackId(), workOrder.getWorkOrderId());
            }
            
            log.info("根据反馈自动生成工单成功, feedbackId: {}, workOrderId: {}",
                    feedback.getFeedbackId(), workOrder.getWorkOrderId());
                    
        } catch (Exception e) {
            log.error("根据反馈生成工单失败, feedbackId: {}", feedback.getFeedbackId(), e);
            // 不抛出异常，避免影响反馈提交
        }
    }
    
    /**
     * 根据反馈类型确定工单类型
     */
    private String determineOrderType(String feedbackType) {
        switch (feedbackType) {
            case "complaint":
                return "repair";
            case "suggestion":
                return "maintenance";
            case "malfunction":
                return "repair";
            default:
                return "other";
        }
    }
    
    /**
     * 从充电订单获取设备信息
     */
    private void setDeviceInfoFromRechargeOrder(WorkOrder workOrder, Long rechargeOrderId) {
        try {
            // 这里需要根据充电订单ID查询充电桩信息
            // 由于当前没有直接的方法，这里留空，可以在后续完善
            // 可以通过注入RechargeOrderService来获取充电桩信息
            log.info("设置充电订单设备信息, rechargeOrderId: {}", rechargeOrderId);
        } catch (Exception e) {
            log.warn("获取充电订单设备信息失败, rechargeOrderId: {}", rechargeOrderId, e);
        }
    }
    
    /**
     * 从换电订单获取设备信息
     */
    private void setDeviceInfoFromSwapOrder(WorkOrder workOrder, Long swapOrderId) {
        try {
            // 这里需要根据换电订单ID查询电池柜信息
            // 由于当前没有直接的方法，这里留空，可以在后续完善
            // 可以通过注入SwapOrderService来获取电池柜信息
            log.info("设置换电订单设备信息, swapOrderId: {}", swapOrderId);
        } catch (Exception e) {
            log.warn("获取换电订单设备信息失败, swapOrderId: {}", swapOrderId, e);
        }
    }
    
    @Override
    public java.util.Map<String, Object> getFeedbacksByPage(int page, int size, String feedbackType,
                                                           String status, String startDate, String endDate) {
        try {
            log.info("获取反馈分页数据, page: {}, size: {}, feedbackType: {}, status: {}, startDate: {}, endDate: {}",
                    page, size, feedbackType, status, startDate, endDate);
            
            // 参数验证
            if (page <= 0) {
                page = 1;
            }
            if (size <= 0) {
                size = 20;
            }
            
            // 计算偏移量
            int offset = (page - 1) * size;
            
            // 获取分页数据
            List<Feedback> feedbacks = feedbackMapper.getFeedbacksByPage(offset, size, feedbackType, status, startDate, endDate);
            int total = feedbackMapper.countFeedbacksByCondition(feedbackType, status, startDate, endDate);
            
            // 构建返回结果
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("records", feedbacks);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("pages", (total + size - 1) / size);
            
            return result;
        } catch (Exception e) {
            log.error("获取反馈分页数据失败", e);
            throw new RuntimeException("获取反馈分页数据失败: " + e.getMessage());
        }
    }
    
    @Override
    public java.util.Map<String, Object> getFeedbackStatistics(String feedbackType, String status,
                                                           String startDate, String endDate) {
        try {
            log.info("获取反馈统计数据, feedbackType: {}, status: {}, startDate: {}, endDate: {}",
                    feedbackType, status, startDate, endDate);
            
            // 获取各状态统计数据
            int total = feedbackMapper.countFeedbacksByCondition(feedbackType, status, startDate, endDate);
            int pending = feedbackMapper.countFeedbacksByCondition(feedbackType, "pending", startDate, endDate);
            int processing = feedbackMapper.countFeedbacksByCondition(feedbackType, "processing", startDate, endDate);
            int resolved = feedbackMapper.countFeedbacksByCondition(feedbackType, "resolved", startDate, endDate);
            
            // 构建返回结果
            java.util.Map<String, Object> statistics = new java.util.HashMap<>();
            statistics.put("total", total);
            statistics.put("pending", pending);
            statistics.put("processing", processing);
            statistics.put("resolved", resolved);
            
            return statistics;
        } catch (Exception e) {
            log.error("获取反馈统计数据失败", e);
            throw new RuntimeException("获取反馈统计数据失败: " + e.getMessage());
        }
    }
    
    @Override
    public java.util.Map<String, Object> exportFeedbacks(String feedbackType, String status,
                                                       String startDate, String endDate) {
        try {
            log.info("导出反馈数据, feedbackType: {}, status: {}, startDate: {}, endDate: {}",
                    feedbackType, status, startDate, endDate);
            
            // 获取所有符合条件的反馈数据（不分页）
            List<Feedback> feedbacks = feedbackMapper.getFeedbacksByPage(0, Integer.MAX_VALUE,
                                                                         feedbackType, status, startDate, endDate);
            
            // 构建返回结果
            java.util.Map<String, Object> exportData = new java.util.HashMap<>();
            exportData.put("data", feedbacks);
            exportData.put("total", feedbacks.size());
            exportData.put("exportTime", LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return exportData;
        } catch (Exception e) {
            log.error("导出反馈数据失败", e);
            throw new RuntimeException("导出反馈数据失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportFeedbacksToExcel(String feedbackType, String status, String startDate, String endDate) {
        try {
            log.info("开始导出用户反馈数据, feedbackType: {}, status: {}, startDate: {}, endDate: {}", feedbackType, status, startDate, endDate);

            // 获取要导出的数据
            List<Feedback> feedbackList = getAllFeedbacks();

            // 应用过滤条件
            if (feedbackType != null && !feedbackType.trim().isEmpty()) {
                feedbackList = feedbackList.stream()
                        .filter(feedback -> feedbackType.equals(feedback.getFeedbackType()))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (status != null && !status.trim().isEmpty()) {
                feedbackList = feedbackList.stream()
                        .filter(feedback -> status.equals(feedback.getStatus()))
                        .collect(java.util.stream.Collectors.toList());
            }

            // 时间范围过滤（这里需要解析时间字符串，假设格式为 yyyy-MM-dd）
            if (startDate != null && !startDate.trim().isEmpty()) {
                java.time.LocalDateTime startDateTime = java.time.LocalDateTime.parse(startDate + " 00:00:00");
                feedbackList = feedbackList.stream()
                        .filter(feedback -> feedback.getCreatedTime() != null && !feedback.getCreatedTime().isBefore(startDateTime))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (endDate != null && !endDate.trim().isEmpty()) {
                java.time.LocalDateTime endDateTime = java.time.LocalDateTime.parse(endDate + " 23:59:59");
                feedbackList = feedbackList.stream()
                        .filter(feedback -> feedback.getCreatedTime() != null && !feedback.getCreatedTime().isAfter(endDateTime))
                        .collect(java.util.stream.Collectors.toList());
            }

            log.info("导出数据条数: {}", feedbackList.size());

            // 创建工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("用户反馈数据");

            // 创建表头
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"反馈ID", "用户ID", "反馈类型", "标题", "描述", "状态", "联系信息", "用户评分", "充电订单ID", "换电订单ID", "管理员备注", "图片地址", "创建时间", "解决时间"};

            org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据
            org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setWrapText(true);

            int rowNum = 1;
            for (Feedback feedback : feedbackList) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(feedback.getFeedbackId() != null ? feedback.getFeedbackId() : 0);
                row.createCell(1).setCellValue(feedback.getUserId() != null ? feedback.getUserId() : 0);
                row.createCell(2).setCellValue(feedback.getFeedbackType() != null ? feedback.getFeedbackType() : "");
                row.createCell(3).setCellValue(feedback.getTitle() != null ? feedback.getTitle() : "");
                row.createCell(4).setCellValue(feedback.getDescription() != null ? feedback.getDescription() : "");
                row.createCell(5).setCellValue(getStatusText(feedback.getStatus()));
                row.createCell(6).setCellValue(feedback.getContactInfo() != null ? feedback.getContactInfo() : "");

                // 评分可能是BigDecimal，需要特殊处理
                org.apache.poi.ss.usermodel.Cell ratingCell = row.createCell(7);
                if (feedback.getUserRating() != null) {
                    ratingCell.setCellValue(feedback.getUserRating().doubleValue());
                } else {
                    ratingCell.setCellValue("");
                }

                row.createCell(8).setCellValue(feedback.getRechargeOrderId() != null ? feedback.getRechargeOrderId() : 0);
                row.createCell(9).setCellValue(feedback.getSwapOrderId() != null ? feedback.getSwapOrderId() : 0);
                row.createCell(10).setCellValue(feedback.getAdminNotes() != null ? feedback.getAdminNotes() : "");
                row.createCell(11).setCellValue(feedback.getImageUrls() != null ? feedback.getImageUrls() : "");

                // 处理时间格式
                org.apache.poi.ss.usermodel.Cell createTimeCell = row.createCell(12);
                if (feedback.getCreatedTime() != null) {
                    createTimeCell.setCellValue(feedback.getCreatedTime().toString());
                } else {
                    createTimeCell.setCellValue("");
                }

                org.apache.poi.ss.usermodel.Cell updateTimeCell = row.createCell(13);
                if (feedback.getResolvedTime() != null) {
                    updateTimeCell.setCellValue(feedback.getResolvedTime().toString());
                } else {
                    updateTimeCell.setCellValue("");
                }
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                // 设置最小列宽
                sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 3000));
            }

            // 写入字节数组
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();

            byte[] result = outputStream.toByteArray();
            log.info("用户反馈数据导出完成，文件大小: {} bytes", result.length);

            return result;
        } catch (Exception e) {
            log.error("导出用户反馈数据失败", e);
            throw new RuntimeException("导出用户反馈数据失败: " + e.getMessage());
        }
    }
    
    @Override
    public int resolveFeedbackByWorkOrderId(Long workOrderId, String adminNotes) {
        log.info("根据工单ID更新反馈状态为已解决, workOrderId: {}, adminNotes: {}", workOrderId, adminNotes);
        
        try {
            if (workOrderId == null || workOrderId <= 0) {
                throw new IllegalArgumentException("工单ID不能为空或小于等于0");
            }
            
            // 构建管理员备注
            String notes = "工单完成自动解决：" + adminNotes;
            
            int result = feedbackMapper.updateFeedbackStatusByWorkOrderId(workOrderId, "resolved", notes);
            log.info("根据工单ID更新反馈状态完成, workOrderId: {}, 更新记录数: {}", workOrderId, result);
            
            return result;
        } catch (Exception e) {
            log.error("根据工单ID更新反馈状态失败, workOrderId: {}", workOrderId, e);
            throw new RuntimeException("根据工单ID更新反馈状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取反馈状态中文描述
     */
    private String getStatusText(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "pending": return "待处理";
            case "in_progress": return "处理中";
            case "resolved": return "已解决";
            case "rejected": return "已拒绝";
            default: return status;
        }
    }

    /**
     * 根据订单编号设置工单的设备信息
     */
    private void setDeviceInfoFromOrderNo(WorkOrder workOrder, String orderNo) {
        try {
            if (orderNo.startsWith("C")) {
                // 充电订单
                String numericId = orderNo.substring(1); // 去掉C前缀
                if (numericId.length() >= 8) {
                    Long orderId = Long.parseLong(numericId.substring(numericId.length() - 8));
                    RechargeOrder rechargeOrder = rechargeOrderMapper.getRechargeOrderById(orderId);
                    if (rechargeOrder != null && rechargeOrder.getPileId() != null) {
                        workOrder.setDeviceId(rechargeOrder.getPileId());
                        workOrder.setDeviceType("charger");
                        // 同时获取stationId
                        ChargingPile chargingPile = chargingPileMapper.getChargingPileById(rechargeOrder.getPileId());
                        if (chargingPile != null && chargingPile.getStationId() != null) {
                            workOrder.setStationId(chargingPile.getStationId());
                        }
                        log.info("充电订单工单设置设备信息成功: deviceId = {}, deviceType = charger, stationId = {}",
                                rechargeOrder.getPileId(), workOrder.getStationId());
                    }
                }
            } else if (orderNo.startsWith("S")) {
                // 换电订单
                String numericId = orderNo.substring(1); // 去掉S前缀
                if (numericId.length() >= 8) {
                    Long orderId = Long.parseLong(numericId.substring(numericId.length() - 8));
                    SwapOrder swapOrder = swapOrderMapper.getSwapOrderById(orderId);
                    if (swapOrder != null && swapOrder.getBatteryId() != null) {
                        workOrder.setDeviceId(swapOrder.getBatteryId());
                        workOrder.setDeviceType("cabinet"); // 修正：换电订单的设备类型应该是cabinet，不是battery
                        // 同时获取stationId
                        Long stationId = getStationIdFromOrderNo(orderNo);
                        if (stationId != null) {
                            workOrder.setStationId(stationId);
                        }
                        log.info("换电订单工单设置设备信息成功: deviceId = {}, deviceType = cabinet, stationId = {}",
                                swapOrder.getBatteryId(), workOrder.getStationId());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("根据订单编号设置工单设备信息失败: orderNo = {}", orderNo, e);
        }
    }

    /**
     * 根据订单编号获取stationId
     * @param orderNo 订单编号
     * @return stationId，如果获取失败返回null
     */
    private Long getStationIdFromOrderNo(String orderNo) {
        try {
            if (orderNo.startsWith("C")) {
                // 充电订单：通过pileId查询ChargingPile获取stationId
                String numericId = orderNo.substring(1); // 去掉C前缀
                if (numericId.length() >= 8) {
                    Long orderId = Long.parseLong(numericId.substring(numericId.length() - 8));
                    RechargeOrder rechargeOrder = rechargeOrderMapper.getRechargeOrderById(orderId);
                    if (rechargeOrder != null && rechargeOrder.getPileId() != null) {
                        ChargingPile chargingPile = chargingPileMapper.getChargingPileById(rechargeOrder.getPileId());
                        if (chargingPile != null && chargingPile.getStationId() != null) {
                            return chargingPile.getStationId();
                        }
                    }
                }
            } else if (orderNo.startsWith("S")) {
                // 换电订单：通过batteryId查询BatteryStorageRecord，再通过slotId查询Slot，最后通过cabinetId查询BatterySwapCabinet获取stationId
                String numericId = orderNo.substring(1); // 去掉S前缀
                if (numericId.length() >= 8) {
                    Long orderId = Long.parseLong(numericId.substring(numericId.length() - 8));
                    SwapOrder swapOrder = swapOrderMapper.getSwapOrderById(orderId);
                    if (swapOrder != null && swapOrder.getBatteryId() != null && swapOrder.getStartTime() != null) {
                        // 查找该电池在订单开始时间附近的存储记录
                        List<BatteryStorageRecord> records = batteryStorageRecordMapper.getStorageRecordsByBatteryId(swapOrder.getBatteryId());
                        BatteryStorageRecord relevantRecord = null;
                        if (records != null && !records.isEmpty()) {
                            // 找到在订单开始时间之前最近的存储记录
                            for (BatteryStorageRecord record : records) {
                                if (record.getStoredTime() != null && 
                                    record.getStoredTime().isBefore(swapOrder.getStartTime()) &&
                                    (relevantRecord == null || record.getStoredTime().isAfter(relevantRecord.getStoredTime()))) {
                                    relevantRecord = record;
                                }
                            }
                        }
                        
                        if (relevantRecord != null && relevantRecord.getSlotId() != null) {
                            Slot slot = slotMapper.getSlotById(relevantRecord.getSlotId());
                            if (slot != null && slot.getCabinetId() != null) {
                                BatterySwapCabinet cabinet = batterySwapCabinetMapper.getBatterySwapCabinetById(slot.getCabinetId());
                                if (cabinet != null && cabinet.getStationId() != null) {
                                    return cabinet.getStationId();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("根据订单编号获取stationId失败: orderNo = {}", orderNo, e);
        }
        return null;
    }
    
    /**
     * 验证手机号码格式
     * @param phoneNumber 手机号码
     * @return 是否为有效的手机号码
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        // 中国大陆手机号格式验证：以1开头，第二位是3-9，总共11位数字
        return phoneNumber != null && phoneNumber.matches("^1[3-9]\\d{9}$");
    }

    /**
     * 检查是否已存在相同设备的工单
     * @param deviceId 设备ID
     * @param deviceType 设备类型 (charger/cabinet)
     * @return 是否存在相同设备的工单
     */
    private boolean hasExistingWorkOrder(Long deviceId, String deviceType) {
        if (deviceId == null || deviceType == null) {
            return false;
        }

        try {
            List<WorkOrder> existingWorkOrders = workOrderMapper.getAllWorkOrders();

            return existingWorkOrders.stream()
                    .anyMatch(order ->
                        deviceId.equals(order.getDeviceId()) &&
                        deviceType.equals(order.getDeviceType()) &&
                        !"completed".equals(order.getStatus())
                    );
        } catch (Exception e) {
            log.error("检查工单去重时发生异常: deviceId={}, deviceType={}", deviceId, deviceType, e);
            return false;
        }
    }
}