package com.chargelink.chargelink.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.service.FeedbackService;

/**
 * 工单事件监听器
 */
@Slf4j
@Component
public class WorkOrderEventListener {

    @Autowired
    private FeedbackService feedbackService;

    /**
     * 处理工单完成事件，自动解决相关用户反馈
     * @param event 工单完成事件
     */
    @EventListener
    @Transactional
    public void handleWorkOrderCompleted(WorkOrderCompletedEvent event) {
        try {
            log.info("处理工单完成事件，自动解决相关反馈, workOrderId: {}, title: {}",
                    event.getWorkOrderId(), event.getTitle());

            if (feedbackService == null) {
                log.warn("FeedbackService未注入，跳过反馈解决逻辑");
                return;
            }

            // 直接根据工单ID更新反馈状态
            int resolvedCount = feedbackService.resolveFeedbackByWorkOrderId(
                event.getWorkOrderId(), 
                event.getResolutionDetails()
            );
            
            if (resolvedCount > 0) {
                log.info("工单完成时自动解决了 {} 个用户反馈, workOrderId: {}",
                        resolvedCount, event.getWorkOrderId());
            } else {
                log.info("未找到与工单关联的用户反馈, workOrderId: {}", event.getWorkOrderId());
            }

        } catch (Exception e) {
            log.error("处理工单完成事件时发生错误, workOrderId: {}",
                    event.getWorkOrderId(), e);
            // 不抛出异常，避免影响主流程
        }
    }
}