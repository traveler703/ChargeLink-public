package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.WorkOrderService;
import com.chargelink.chargelink.domain.WorkOrder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Slf4j
@Tag(name = "work-order", description = "工单管理接口")
@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    @Autowired
    private WorkOrderService workOrderService;

    // 获取全部工单或按状态过滤
    @GetMapping
    @Operation(summary = "获取所有工单")
    public CommonResult<?> list(@RequestParam(required = false) String status) {
        return CommonResult.success(workOrderService.list(status));
    }

    // 获取单个工单详情
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取工单详情")
    public CommonResult<?> getById(@PathVariable Long id) {
        return CommonResult.success(workOrderService.getById(id));
    }

    // 根据维修人员ID获取所有工单
    @GetMapping("/staff/{staffId}")
    @Operation(summary = "根据维修人员ID获取所有工单", description = "返回指定维修人员的所有工单（staffId值等于输入值的工单）")
    public CommonResult<?> getByStaffId(@PathVariable Long staffId) {
        return CommonResult.success(workOrderService.getWorkOrdersByStaffId(staffId));
    }

    // 创建工单
    @PostMapping
    @Operation(summary = "创建工单")
    public CommonResult<?> create(@RequestBody WorkOrder workOrder) {
        log.info("Controller收到创建工单请求, workOrder: {}", workOrder);
        workOrderService.create(workOrder);
        return CommonResult.success("工单创建成功");
    }

    // 更新工单
    @PutMapping("/{id}")
    @Operation(summary = "更新工单信息")
    public CommonResult<?> update(@PathVariable Long id, @RequestBody WorkOrder workOrder) {
        log.info("Controller收到更新请求, id: {}, workOrder: {}", id, workOrder);
        workOrder.setWorkOrderId(id);
        workOrderService.update(workOrder);
        return CommonResult.success("工单更新成功");
    }

    // 分配工单
    @PutMapping("/{id}/assign")
    @Operation(summary = "分配工单给运维人员")
    public CommonResult<?> assign(@PathVariable Long id, @RequestParam Long staffId) {
        workOrderService.assign(id, staffId);
        return CommonResult.success("工单已分配");
    }

    // 完成工单
    @PutMapping("/{id}/complete")
    @Operation(summary = "完成工单")
    public CommonResult<?> complete(@PathVariable Long id,
                                    @RequestParam String resolutionDetails) {
        workOrderService.complete(id, resolutionDetails);
        return CommonResult.success("工单已完成");
    }

    // 删除工单
    @DeleteMapping("/{id}")
    @Operation(summary = "删除工单")
    public CommonResult<?> delete(@PathVariable Long id) {
        workOrderService.delete(id);
        return CommonResult.success("工单已删除");
    }

    // Excel导出工单
    @GetMapping("/export")
    @Operation(summary = "Excel导出工单数据", description = "导出工单数据为Excel文件")
    public ResponseEntity<byte[]> exportWorkOrders(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {
        try {
            log.info("导出工单数据, status: {}, startDate: {}, endDate: {}", status, startDate, endDate);
            byte[] excelData = workOrderService.exportWorkOrdersToExcel(status, startDate, endDate);

            String fileName = "工单数据_" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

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
            log.error("导出工单数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
