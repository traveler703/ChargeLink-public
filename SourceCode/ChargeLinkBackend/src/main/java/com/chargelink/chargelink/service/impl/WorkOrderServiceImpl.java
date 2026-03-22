package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

import com.chargelink.chargelink.domain.WorkOrder;
import com.chargelink.chargelink.domain.OperationStaff;
import com.chargelink.chargelink.mapper.WorkOrderMapper;
import com.chargelink.chargelink.mapper.OperationStaffMapper;
import com.chargelink.chargelink.mapper.RegionalManagerMapper;
import com.chargelink.chargelink.service.WorkOrderService;
import com.chargelink.chargelink.service.DispatchService;
import com.chargelink.chargelink.event.WorkOrderCompletedEvent;

@Service
public class WorkOrderServiceImpl implements WorkOrderService {

    private static final Logger log = LoggerFactory.getLogger(WorkOrderServiceImpl.class);

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private OperationStaffMapper operationStaffMapper;

    @Autowired
    private RegionalManagerMapper regionalManagerMapper;

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public List<WorkOrder> list(String status) {
        try {
            log.info("获取工单列表, status: {}", status);
            if (status == null || status.trim().isEmpty()) {
                return workOrderMapper.getAllWorkOrders();
            } else {
                return workOrderMapper.getWorkOrdersByStatus(status);
            }
        } catch (Exception e) {
            log.error("获取工单列表失败", e);
            throw new RuntimeException("获取工单列表失败: " + e.getMessage());
        }
    }

    @Override
    public WorkOrder getById(Long id) {
        try {
            log.info("根据ID获取工单, id: {}", id);
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("工单ID不能为空或小于等于0");
            }

            WorkOrder workOrder = workOrderMapper.getWorkOrderById(id);
            if (workOrder == null) {
                throw new RuntimeException("工单不存在，id: " + id);
            }
            return workOrder;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取工单失败, id: {}", id, e);
            throw new RuntimeException("获取工单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void create(WorkOrder workOrder) {
        try {
            log.info("创建工单, title: {}, orderType: {}", workOrder.getTitle(), workOrder.getOrderType());

            // 参数验证
            validateWorkOrder(workOrder);

            // 验证运维人员是否存在（如果指定了运维人员）
            if (workOrder.getStaffId() != null &&
                    operationStaffMapper.getOperationStaffById(workOrder.getStaffId()) == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + workOrder.getStaffId());
            }

            // 验证管理员是否存在（如果指定了管理员）
            if (workOrder.getAdminId() != null &&
                    regionalManagerMapper.getRegionalManagerById(workOrder.getAdminId()) == null) {
                throw new RuntimeException("管理员不存在，adminId: " + workOrder.getAdminId());
            }

            // 设置默认值
            if (workOrder.getStatus() == null) {
                workOrder.setStatus("pending");
            }
            workOrder.setCreatedTime(LocalDateTime.now());
            workOrder.setLastUpdated(LocalDateTime.now());

            int result = workOrderMapper.addWorkOrder(workOrder);
            if (result <= 0) {
                throw new RuntimeException("工单创建失败");
            }
            log.info("工单创建成功, workOrderId: {}", workOrder.getWorkOrderId());

            if (workOrder.getStaffId() == null) {
                autoAssignWorkOrder(workOrder);
            }
        } catch (IllegalArgumentException e) {
            log.warn("工单参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("创建工单失败: {}", workOrder, e);
            throw new RuntimeException("创建工单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void update(WorkOrder workOrder) {
        try {
            log.info("更新工单方法被调用, workOrderId: {}, workOrder对象: {}",
                    workOrder.getWorkOrderId(), workOrder.toString());

            // 参数验证
            validateWorkOrderUpdate(workOrder);

            // 验证工单是否存在
            WorkOrder existing = workOrderMapper.getWorkOrderById(workOrder.getWorkOrderId());
            if (existing == null) {
                throw new RuntimeException("工单不存在，workOrderId: " + workOrder.getWorkOrderId());
            }

            // 验证运维人员是否存在（如果指定了运维人员）
            if (workOrder.getStaffId() != null &&
                    operationStaffMapper.getOperationStaffById(workOrder.getStaffId()) == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + workOrder.getStaffId());
            }

            // 验证管理员是否存在（如果指定了管理员）
            if (workOrder.getAdminId() != null &&
                    regionalManagerMapper.getRegionalManagerById(workOrder.getAdminId()) == null) {
                throw new RuntimeException("管理员不存在，adminId: " + workOrder.getAdminId());
            }

            // 处理前端传递的"null"字符串
            log.info("规范化前的工单数据: {}", workOrder);
            normalizeWorkOrderFields(workOrder);
            log.info("规范化后的工单数据: {}", workOrder);

            // 设置必须的字段
            workOrder.setWorkOrderId(existing.getWorkOrderId());
            workOrder.setCreatedTime(existing.getCreatedTime());

            // 只有前端明确传递且验证通过的字段才会被更新
            // 不需要设置null值为原有值，让MyBatis动态SQL处理

            // 更新最后修改时间
            workOrder.setLastUpdated(LocalDateTime.now());

            log.info("准备更新工单, workOrderId: {}, updateData: {}", workOrder.getWorkOrderId(), workOrder);
            log.info("字段详情 - title: {}, description: {}, orderType: {}, status: {}, staffId: {}, adminId: {}, stationId: {}, deviceId: {}, deviceType: {}, deadline: {}",
                     workOrder.getTitle(), workOrder.getDescription(), workOrder.getOrderType(), workOrder.getStatus(),
                     workOrder.getStaffId(), workOrder.getAdminId(), workOrder.getStationId(),
                     workOrder.getDeviceId(), workOrder.getDeviceType(), workOrder.getDeadline());

            int result = workOrderMapper.updateWorkOrder(workOrder);
            if (result <= 0) {
                log.error("工单更新失败, 无记录被更新, workOrderId: {}", workOrder.getWorkOrderId());
                throw new RuntimeException("工单更新失败");
            }
            log.info("工单更新成功, workOrderId: {}, 影响行数: {}", workOrder.getWorkOrderId(), result);
        } catch (Exception e) {
            log.error("更新工单失败, workOrderId: {}", workOrder.getWorkOrderId(), e);
            throw new RuntimeException("更新工单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void assign(Long id, Long staffId) {
        try {
            log.info("分配工单, id: {}, staffId: {}", id, staffId);

            if (id == null || id <= 0) {
                throw new IllegalArgumentException("工单ID不能为空或小于等于0");
            }
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("运维人员ID不能为空或小于等于0");
            }

            // 验证工单是否存在
            WorkOrder existing = workOrderMapper.getWorkOrderById(id);
            if (existing == null) {
                throw new RuntimeException("工单不存在，id: " + id);
            }

            // 验证运维人员是否存在
            if (operationStaffMapper.getOperationStaffById(staffId) == null) {
                throw new RuntimeException("运维人员不存在，staffId: " + staffId);
            }

            // 检查工单状态
            if (!"pending".equals(existing.getStatus())) {
                throw new RuntimeException("只能分配待处理的工单");
            }

            int result = workOrderMapper.assignWorkOrder(id, staffId);
            if (result <= 0) {
                throw new RuntimeException("工单分配失败");
            }
            log.info("工单分配成功, id: {}, staffId: {}", id, staffId);
        } catch (Exception e) {
            log.error("分配工单失败, id: {}, staffId: {}", id, staffId, e);
            throw new RuntimeException("分配工单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void complete(Long id, String resolutionDetails) {
        try {
            log.info("完成工单, id: {}, resolutionDetails: {}", id, resolutionDetails);

            if (id == null || id <= 0) {
                throw new IllegalArgumentException("工单ID不能为空或小于等于0");
            }
            if (resolutionDetails == null || resolutionDetails.trim().isEmpty()) {
                throw new IllegalArgumentException("解决方案详情不能为空");
            }

            // 验证工单是否存在
            WorkOrder existing = workOrderMapper.getWorkOrderById(id);
            if (existing == null) {
                throw new RuntimeException("工单不存在，id: " + id);
            }

            // 检查工单状态
            if (!"assigned".equals(existing.getStatus())) {
                throw new RuntimeException("只能完成已分配的工单");
            }

            int result = workOrderMapper.completeWorkOrder(id, resolutionDetails);
            if (result <= 0) {
                throw new RuntimeException("工单完成失败");
            }
            log.info("工单完成成功, id: {}", id);
            if (eventPublisher != null) {
                eventPublisher.publishEvent(new WorkOrderCompletedEvent(this, id, existing.getTitle(), resolutionDetails));
            }
        } catch (Exception e) {
            log.error("完成工单失败, id: {}", id, e);
            throw new RuntimeException("完成工单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        try {
            log.info("删除工单, id: {}", id);

            if (id == null || id <= 0) {
                throw new IllegalArgumentException("工单ID不能为空或小于等于0");
            }

            // 验证工单是否存在
            WorkOrder existing = workOrderMapper.getWorkOrderById(id);
            if (existing == null) {
                throw new RuntimeException("工单不存在，id: " + id);
            }

            // 检查工单状态，只有取消或完成的工单可以删除
            if (!"cancelled".equals(existing.getStatus()) && !"completed".equals(existing.getStatus())) {
                throw new RuntimeException("只能删除已取消或已完成的工单");
            }

            int result = workOrderMapper.deleteWorkOrder(id);
            if (result <= 0) {
                throw new RuntimeException("工单删除失败");
            }
            log.info("工单删除成功, id: {}", id);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除工单失败, id: {}", id, e);
            throw new RuntimeException("删除工单失败: " + e.getMessage());
        }
    }

    /**
     * 验证工单参数（创建时使用）
     */
    private void validateWorkOrder(WorkOrder workOrder) {
        if (workOrder == null) {
            throw new IllegalArgumentException("工单信息不能为空");
        }
        if (workOrder.getTitle() == null || workOrder.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("工单标题不能为空");
        }
        if (workOrder.getDescription() == null || workOrder.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("工单描述不能为空");
        }
        if (workOrder.getOrderType() == null || workOrder.getOrderType().trim().isEmpty()) {
            throw new IllegalArgumentException("工单类型不能为空");
        }
    }

    /**
     * 验证工单更新参数（更新时使用）
     */
    private void validateWorkOrderUpdate(WorkOrder workOrder) {
        if (workOrder == null) {
            throw new IllegalArgumentException("工单信息不能为空");
        }
        // 更新时标题可以为空，但如果提供了则不能为空
        if (workOrder.getTitle() != null && workOrder.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("工单标题不能为空");
        }
        // 更新时描述可以为空，但如果提供了则不能为空
        if (workOrder.getDescription() != null && workOrder.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("工单描述不能为空");
        }
        // 更新时类型可以为空，但如果提供了则不能为空
        if (workOrder.getOrderType() != null && workOrder.getOrderType().trim().isEmpty()) {
            throw new IllegalArgumentException("工单类型不能为空");
        }
    }

    /**
     * 规范化工单字段，将字符串"null"转换为真正的null值
     */
    private void normalizeWorkOrderFields(WorkOrder workOrder) {
        if (workOrder == null) {
            return;
        }

        // 处理字符串字段中的"null"值
        if ("null".equals(workOrder.getTitle())) {
            workOrder.setTitle(null);
        }
        if ("null".equals(workOrder.getDescription())) {
            workOrder.setDescription(null);
        }
        if ("null".equals(workOrder.getOrderType())) {
            workOrder.setOrderType(null);
        }
        if ("null".equals(workOrder.getStatus())) {
            workOrder.setStatus(null);
        }
        if ("null".equals(workOrder.getResolutionDetails())) {
            workOrder.setResolutionDetails(null);
        }
        if ("null".equals(workOrder.getDeviceType())) {
            workOrder.setDeviceType(null);
        }
    }

    /**
     * 自动分配工单给最合适的运维人员
     * 使用智能派单算法（基于距离 + 负载权重）
     */
    private void autoAssignWorkOrder(WorkOrder workOrder) {
        if (workOrder == null || workOrder.getWorkOrderId() == null) {
            log.warn("自动分配工单失败：工单信息为空或未生成ID");
            return;
        }

        // 使用智能派单服务进行分配
        Long bestStaffId = dispatchService.dispatchWorkOrder(workOrder);
        
        if (bestStaffId == null) {
            log.warn("智能派单未找到合适人选，工单{}暂时保持待分配状态", workOrder.getWorkOrderId());
            return;
        }

        // 执行分配
        int assignResult = workOrderMapper.assignWorkOrder(workOrder.getWorkOrderId(), bestStaffId);
        if (assignResult > 0) {
            log.info("工单{}智能派单成功，分配给运维人员{}", workOrder.getWorkOrderId(), bestStaffId);
        } else {
            log.warn("工单{}分配给运维人员{}失败", workOrder.getWorkOrderId(), bestStaffId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportWorkOrdersToExcel(String status, String startDate, String endDate) {
        try {
            log.info("开始导出工单数据, status: {}, startDate: {}, endDate: {}", status, startDate, endDate);

            // 获取要导出的数据
            List<WorkOrder> workOrderList = getAllWorkOrders();

            // 应用过滤条件
            if (status != null && !status.trim().isEmpty()) {
                workOrderList = workOrderList.stream()
                        .filter(order -> status.equals(order.getStatus()))
                        .collect(java.util.stream.Collectors.toList());
            }

            // 时间范围过滤（这里需要解析时间字符串，假设格式为 yyyy-MM-dd）
            if (startDate != null && !startDate.trim().isEmpty()) {
                java.time.LocalDateTime startDateTime = java.time.LocalDateTime.parse(startDate + " 00:00:00");
                workOrderList = workOrderList.stream()
                        .filter(order -> order.getCreatedTime() != null && !order.getCreatedTime().isBefore(startDateTime))
                        .collect(java.util.stream.Collectors.toList());
            }

            if (endDate != null && !endDate.trim().isEmpty()) {
                java.time.LocalDateTime endDateTime = java.time.LocalDateTime.parse(endDate + " 23:59:59");
                workOrderList = workOrderList.stream()
                        .filter(order -> order.getCreatedTime() != null && !order.getCreatedTime().isAfter(endDateTime))
                        .collect(java.util.stream.Collectors.toList());
            }

            log.info("导出数据条数: {}", workOrderList.size());

            // 创建工作簿
            org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("工单数据");

            // 创建表头
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = {"工单ID", "标题", "描述", "工单类型", "状态", "优先级", "分配的运维人员ID", "分配的管理员ID", "站点ID", "设备ID", "设备类型", "截止时间", "创建时间", "最后更新时间", "解决方案详情"};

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
            for (WorkOrder workOrder : workOrderList) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(workOrder.getWorkOrderId() != null ? workOrder.getWorkOrderId() : 0);
                row.createCell(1).setCellValue(workOrder.getTitle() != null ? workOrder.getTitle() : "");
                row.createCell(2).setCellValue(workOrder.getDescription() != null ? workOrder.getDescription() : "");
                row.createCell(3).setCellValue(workOrder.getOrderType() != null ? workOrder.getOrderType() : "");
                row.createCell(4).setCellValue(getStatusText(workOrder.getStatus()));
                row.createCell(5).setCellValue(0); // WorkOrder可能没有Priority字段，设为默认值
                row.createCell(6).setCellValue(workOrder.getStaffId() != null ? workOrder.getStaffId() : 0);
                row.createCell(7).setCellValue(workOrder.getAdminId() != null ? workOrder.getAdminId() : 0);
                row.createCell(8).setCellValue(workOrder.getStationId() != null ? workOrder.getStationId() : 0);
                row.createCell(9).setCellValue(workOrder.getDeviceId() != null ? workOrder.getDeviceId().toString() : "");
                row.createCell(10).setCellValue(workOrder.getDeviceType() != null ? workOrder.getDeviceType() : "");

                // 处理时间格式
                org.apache.poi.ss.usermodel.Cell deadlineCell = row.createCell(11);
                if (workOrder.getDeadline() != null) {
                    deadlineCell.setCellValue(workOrder.getDeadline().toString());
                } else {
                    deadlineCell.setCellValue("");
                }

                org.apache.poi.ss.usermodel.Cell createTimeCell = row.createCell(12);
                if (workOrder.getCreatedTime() != null) {
                    createTimeCell.setCellValue(workOrder.getCreatedTime().toString());
                } else {
                    createTimeCell.setCellValue("");
                }

                org.apache.poi.ss.usermodel.Cell updateTimeCell = row.createCell(13);
                if (workOrder.getLastUpdated() != null) {
                    updateTimeCell.setCellValue(workOrder.getLastUpdated().toString());
                } else {
                    updateTimeCell.setCellValue("");
                }

                row.createCell(14).setCellValue(workOrder.getResolutionDetails() != null ? workOrder.getResolutionDetails() : "");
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
            log.info("工单数据导出完成，文件大小: {} bytes", result.length);

            return result;
        } catch (Exception e) {
            log.error("导出工单数据失败", e);
            throw new RuntimeException("导出工单数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取工单状态中文描述
     */
    private String getStatusText(String status) {
        if (status == null) return "未知";
        switch (status) {
            case "pending": return "待处理";
            case "in_progress": return "进行中";
            case "completed": return "已完成";
            case "cancelled": return "已取消";
            default: return status;
        }
    }

    /**
     * 获取所有工单（用于导出）
     */
    private List<WorkOrder> getAllWorkOrders() {
        try {
            return workOrderMapper.getAllWorkOrders();
        } catch (Exception e) {
            log.error("获取所有工单失败", e);
            throw new RuntimeException("获取所有工单失败: " + e.getMessage());
        }
    }

    @Override
    public List<WorkOrder> getWorkOrdersByStaffId(Long staffId) {
        try {
            log.info("根据维修人员ID获取工单列表, staffId: {}", staffId);
            if (staffId == null || staffId <= 0) {
                throw new IllegalArgumentException("维修人员ID不能为空或小于等于0");
            }
            return workOrderMapper.getWorkOrdersByStaffId(staffId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据维修人员ID获取工单列表失败, staffId: {}", staffId, e);
            throw new RuntimeException("获取工单列表失败: " + e.getMessage());
        }
    }
}
