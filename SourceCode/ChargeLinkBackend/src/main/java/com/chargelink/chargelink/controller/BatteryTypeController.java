package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.BatteryTypeService;
import com.chargelink.chargelink.domain.BatteryType;
import java.util.List;

@Slf4j
@Tag(name = "battery-type", description = "电池类型管理接口")
@RestController
@RequestMapping("/api")
public class BatteryTypeController {

    @Autowired
    private BatteryTypeService batteryTypeService;

    @Operation(summary = "获取所有电池类型", description = "从数据库中获取所有电池类型数据，返回电池类型列表")
    @GetMapping("/battery-types")
    public CommonResult<?> getAllBatteryTypes() {
        try {
            List<BatteryType> batteryTypes = batteryTypeService.getAllBatteryTypes();
            return CommonResult.success(batteryTypes);
        } catch (Exception e) {
            log.error("获取电池类型列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "根据ID获取电池类型", description = "根据电池类型ID获取电池类型详细信息")
    @GetMapping("/battery-types/{id}")
    public CommonResult<?> getBatteryTypeById(@PathVariable Long id) {
        try {
            BatteryType batteryType = batteryTypeService.getBatteryTypeById(id);
            return CommonResult.success(batteryType);
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.NOT_FOUND.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取电池类型信息失败, id: {}", id, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取电池类型信息失败");
        }
    }

    @Operation(
        summary = "添加新电池类型", 
        description = "向数据库中添加一个新电池类型。\n\n" +
                     "必需字段：\n" +
                     "- type: 电池类型名称（例如：\"锂电池48V20Ah\"）\n\n" +
                     "注意事项：\n" +
                     "- 电池类型名称不能为空\n" +
                     "- 电池类型名称不能重复"
    )
    @PostMapping("/battery-types")
    public CommonResult<?> addBatteryType(@RequestBody BatteryType batteryType) {
        try {
            int result = batteryTypeService.addBatteryType(batteryType);
            if (result > 0) {
                return CommonResult.success("电池类型添加成功", batteryType);
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池类型添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加电池类型失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "删除电池类型", 
        description = "根据电池类型ID删除指定电池类型。\n\n" +
                     "注意事项：\n" +
                     "- 电池类型ID必须存在\n" +
                     "- 删除前会检查电池类型是否存在"
    )
    @DeleteMapping("/battery-types/{id}")
    public CommonResult<?> deleteBatteryType(@PathVariable Long id) {
        try {
            int result = batteryTypeService.deleteBatteryType(id);
            if (result > 0) {
                return CommonResult.success("电池类型删除成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "电池类型删除失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("删除电池类型失败, id: {}", id, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }
}

