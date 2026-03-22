package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.ChargingStationService;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.DTO.PageResult;
import java.util.List;

@Slf4j
@Tag(name = "charging-station", description = "充电站管理接口")
@RestController
@RequestMapping("/api")
public class ChargingStationController {

    @Autowired
    private ChargingStationService chargingStationService;

    @Operation(summary = "获取所有充电站", description = "从数据库中获取所有充电站数据，返回充电站列表")
    @GetMapping("/charging-stations")
    public CommonResult<?> getAllChargingStations() {
        return CommonResult.success(chargingStationService.getAllChargingStations());
    }

    @Operation(summary = "分页获取充电站", description = "分页获取充电站列表，支持按充电站类型和状态筛选")
    @GetMapping("/charging-stations/page")
    public CommonResult<?> getChargingStationsByPage(
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String stationType,
            @RequestParam(required = false) String status) {
        try {
            PageResult<ChargingStation> pageResult = chargingStationService.getChargingStationsByPage(currentPage, pageSize, stationType, status);
            return CommonResult.success(pageResult);
        } catch (Exception e) {
            log.error("分页获取充电站列表失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "分页获取充电站列表失败，请稍后重试");
        }
    }

    @Operation(summary = "根据ID获取充电站", description = "根据充电站ID获取充电站详细信息")
    @GetMapping("/charging-stations/{stationId}")
    public CommonResult<?> getChargingStationById(@PathVariable Long stationId) {
        return CommonResult.success(chargingStationService.getChargingStationById(stationId));
    }

    @Operation(
        summary = "添加新充电站", 
        description = "向数据库中添加一个新充电站。\n\n" +
                     "必需字段：\n" +
                     "- stationName: 充电站名称\n" +
                     "- locationAddress: 位置地址（将调用高德地图API进行地理编码）\n" +
                     "- stationType: 充电站类型\n" +
                     "- status: 充电站状态\n" +
                     "- operationHours: 运营时间（可选）\n" +
                     "- contactPhone: 联系电话（可选）\n\n" +
                     "流程：\n" +
                     "1. 验证输入参数\n" +
                     "2. 检查地址是否已存在（不能重复）\n" +
                     "3. 调用高德地图API获取地址的经纬度和详细信息\n" +
                     "4. 保存充电站信息（包括国家、省份、区县、GPS坐标等）\n\n" +
                     "返回：创建的充电站信息"
    )
    @PostMapping("/charging-stations")
    public CommonResult<?> addChargingStation(@RequestBody ChargingStation chargingStation) {
        try {
            int result = chargingStationService.addChargingStation(chargingStation);
            if (result > 0) {
                return CommonResult.success("充电站添加成功", chargingStation);
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电站添加失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("添加充电站失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "更新充电站信息", description = "根据充电站ID更新充电站的详细信息，返回受影响的行数")
    @PutMapping("/charging-stations/{stationId}")
    public CommonResult<?> updateChargingStation(@PathVariable Long stationId, @RequestBody ChargingStation chargingStation) {
        chargingStation.setStationId(stationId);
        return CommonResult.success(chargingStationService.updateChargingStation(chargingStation));
    }

    @Operation(summary = "更新充电站状态", description = "根据充电站ID更新充电站状态")
    @PutMapping("/charging-stations/{stationId}/status")
    public CommonResult<?> updateChargingStationStatus(@PathVariable Long stationId, @RequestParam String status) {
        try {
            // 验证充电站是否存在
            ChargingStation existingStation = chargingStationService.getChargingStationById(stationId);
            if (existingStation == null) {
                return CommonResult.error(HttpStatus.NOT_FOUND.value(), "充电站不存在，stationId: " + stationId);
            }

            // 验证状态参数
            if (status == null || status.trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "状态参数不能为空");
            }

            int result = chargingStationService.updateChargingStationStatus(stationId, status);
            if (result > 0) {
                log.info("充电站状态更新成功, stationId: {}, status: {}", stationId, status);
                return CommonResult.success("充电站状态更新成功");
            } else {
                return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "充电站状态更新失败");
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("更新充电站状态失败, stationId: {}, status: {}", stationId, status, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "更新充电站状态失败");
        }
    }

    @Operation(summary = "删除充电站", description = "根据充电站ID删除指定充电站，返回受影响的行数")
    @DeleteMapping("/charging-stations/{stationId}")
    public CommonResult<?> deleteChargingStation(@PathVariable Long stationId) {
        return CommonResult.success(chargingStationService.deleteChargingStation(stationId));
    }

    @Operation(
        summary = "查询附近充电站", 
        description = "根据中心点坐标和搜索半径查询附近的充电站。\n\n" +
                     "参数说明：\n" +
                     "- latitude: 中心点纬度（必填，范围：-90 到 90）\n" +
                     "- longitude: 中心点经度（必填，范围：-180 到 180）\n" +
                     "- radius: 搜索半径（可选，单位：公里，默认5公里，最大50公里）\n\n" +
                     "功能说明：\n" +
                     "1. 支持管理员当前坐标查询附近站点\n" +
                     "2. 支持手动输入坐标查询指定位置的站点\n" +
                     "3. 支持调整搜索半径查看更远地方的站点\n" +
                     "4. 返回结果按距离从近到远排序\n\n" +
                     "返回：指定范围内的充电站列表（按距离排序）"
    )
    @GetMapping("/charging-stations/nearby")
    public CommonResult<?> findNearbyStations(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false, defaultValue = "5.0") Double radius) {
        try {
            List<ChargingStation> stations = chargingStationService.findNearbyStations(latitude, longitude, radius);
            return CommonResult.success("查询成功", stations);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("查询附近充电站失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "查询附近充电站失败: " + e.getMessage());
        }
    }

    @Operation(
        summary = "搜索充电站", 
        description = "根据充电站名称或地址进行相似度匹配搜索。\n\n" +
                     "参数说明：\n" +
                     "- keyword: 搜索关键词（必填，可以是充电站名称或地址的全部或部分内容）\n\n" +
                     "功能说明：\n" +
                     "1. 支持按充电站名称模糊搜索\n" +
                     "2. 支持按地址模糊搜索\n" +
                     "3. 同时搜索站名和地址字段\n" +
                     "4. 返回所有包含关键词的充电站\n\n" +
                     "返回：匹配的充电站列表"
    )
    @GetMapping("/charging-stations/search")
    public CommonResult<?> searchChargingStations(@RequestParam String keyword) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "搜索关键词不能为空");
            }
            
            List<ChargingStation> stations = chargingStationService.searchChargingStations(keyword.trim());
            return CommonResult.success("搜索成功", stations);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("搜索充电站失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "搜索充电站失败: " + e.getMessage());
        }
    }

    @Operation(
        summary = "搜索充电站（用于下拉框）",
        description = "根据站点名称或地址进行模糊搜索，用于下拉框选择。\n\n" +
                     "参数说明：\n" +
                     "- keyword: 搜索关键词（站点名称或地址），可为空（返回前10条）\n" +
                     "- limit: 限制返回数量，默认10，最大10\n\n" +
                     "返回：匹配的充电站列表（最多10条），按匹配度排序"
    )
    @GetMapping("/charging-stations/search/select")
    public CommonResult<List<ChargingStation>> searchChargingStationsForSelect(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        try {
            // 限制最大返回数量为10
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            if (limit > 10) {
                limit = 10;
            }
            
            List<ChargingStation> stations = chargingStationService.searchChargingStationsWithLimit(
                    keyword != null ? keyword.trim() : "", 
                    limit
            );
            return CommonResult.success("搜索成功", stations);
        } catch (Exception e) {
            log.error("搜索充电站失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "搜索充电站失败: " + e.getMessage());
        }
    }

    @Operation(
        summary = "搜索充电站用于下拉框", 
        description = "根据充电站名称进行模糊匹配搜索，用于下拉框选择。\n\n" +
                     "参数说明：\n" +
                     "- keyword: 搜索关键词（可选，站点名称，为空时返回前10条）\n\n" +
                     "功能说明：\n" +
                     "1. 支持按充电站名称模糊搜索\n" +
                     "2. 输入越精确的站点名，返回越精确的匹配结果\n" +
                     "3. 优先返回以关键词开头的站点\n" +
                     "4. 最多返回10条记录\n\n" +
                     "返回：匹配的充电站列表（最多10条）"
    )
    @GetMapping("/charging-stations/search-for-select")
    public CommonResult<?> searchStationsForSelect(@RequestParam(required = false) String keyword) {
        try {
            List<ChargingStation> stations = chargingStationService.searchStationsForSelect(keyword);
            return CommonResult.success("搜索成功", stations);
        } catch (Exception e) {
            log.error("搜索充电站用于下拉框失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "搜索充电站失败: " + e.getMessage());
        }
    }
}