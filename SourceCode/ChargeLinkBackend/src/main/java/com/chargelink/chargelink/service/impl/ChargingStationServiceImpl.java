package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.ChargingPile;
import com.chargelink.chargelink.domain.ChargingStation;
import com.chargelink.chargelink.mapper.ChargingStationMapper;
import com.chargelink.chargelink.service.ChargingStationService;
import com.chargelink.chargelink.mapper.ChargingPileMapper;
import com.chargelink.chargelink.Util.AmapGeocodeUtil;
import com.chargelink.chargelink.DTO.PageResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ChargingStationServiceImpl implements ChargingStationService {

    @Autowired
    private ChargingStationMapper chargingStationMapper;

    @Autowired
    private ChargingPileMapper chargingPileMapper;

    @Autowired
    private AmapGeocodeUtil amapGeocodeUtil;

    @Override
    public List<ChargingStation> getAllChargingStations() {
        try {
            log.debug("获取所有充电站列表");
            List<ChargingStation> chargingStations = chargingStationMapper.getAllChargingStations();
            log.info("成功获取 {} 个充电站", chargingStations.size());
            return chargingStations;
        } catch (Exception e) {
            log.error("获取所有充电站列表失败", e);
            throw new RuntimeException("获取充电站列表失败", e);
        }
    }

    @Override
    public ChargingStation getChargingStationById(Long stationId) {
        if (stationId == null || stationId <= 0) {
            log.warn("获取充电站信息失败：充电站ID无效, stationId: {}", stationId);
            throw new IllegalArgumentException("充电站ID不能为空且必须大于0");
        }

        try {
            log.debug("根据ID获取充电站信息, stationId: {}", stationId);
            ChargingStation chargingStation = chargingStationMapper.getChargingStationById(stationId);
            if (chargingStation == null) {
                log.warn("充电站不存在, stationId: {}", stationId);
                throw new RuntimeException("充电站不存在，stationId: " + stationId);
            }
            log.debug("成功获取充电站信息, stationId: {}", stationId);
            return chargingStation;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("根据ID获取充电站信息失败, stationId: {}", stationId, e);
            throw new RuntimeException("获取充电站信息失败", e);
        }
    }

    @Override
    @Transactional
    public int addChargingStation(ChargingStation chargingStation) {
        if (chargingStation == null) {
            log.warn("添加充电站失败：充电站对象为空");
            throw new IllegalArgumentException("充电站对象不能为空");
        }

        // 参数验证
        if (chargingStation.getStationName() == null || chargingStation.getStationName().trim().isEmpty()) {
            throw new IllegalArgumentException("充电站名称不能为空");
        }
        if (chargingStation.getLocationAddress() == null || chargingStation.getLocationAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("位置地址不能为空");
        }
        if (chargingStation.getStationType() == null || chargingStation.getStationType().trim().isEmpty()) {
            throw new IllegalArgumentException("充电站类型不能为空");
        }
        if (chargingStation.getStatus() == null || chargingStation.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("充电站状态不能为空");
        }

        try {
            log.info("开始添加充电站, stationName: {}, location: {}",
                    chargingStation.getStationName(), chargingStation.getLocationAddress());

            // 检查地址是否已存在
            String locationAddress = chargingStation.getLocationAddress().trim();
            ChargingStation existingStation = chargingStationMapper.getChargingStationByAddress(locationAddress);
            if (existingStation != null) {
                log.warn("添加充电站失败：地址已存在, locationAddress: {}", locationAddress);
                throw new RuntimeException("该地址已存在充电站，地址: " + locationAddress);
            }

            // 调用高德地图API获取地理编码信息
            log.info("调用高德地图API获取地址信息, address: {}", locationAddress);
            AmapGeocodeUtil.GeocodeResult geocodeResult = amapGeocodeUtil.geocodeAddress(locationAddress);
            
            if (!geocodeResult.isSuccess()) {
                log.error("高德地图API调用失败: {}", geocodeResult.getInfo());
                throw new RuntimeException("地址解析失败: " + geocodeResult.getInfo());
            }

            // 使用高德返回的格式化地址
            String formattedAddress = geocodeResult.getFormattedAddress();
            if (formattedAddress != null && !formattedAddress.trim().isEmpty()) {
                chargingStation.setLocationAddress(formattedAddress);
                log.info("使用高德地图格式化地址: {}", formattedAddress);
            }

            // 设置地理信息
            chargingStation.setCountry(geocodeResult.getCountry());
            chargingStation.setProvince(geocodeResult.getProvince());
            chargingStation.setCity(geocodeResult.getCity());
            chargingStation.setDistrict(geocodeResult.getDistrict());

            // 设置GPS坐标（格式：经度,纬度）
            if (geocodeResult.getLongitude() != null && geocodeResult.getLatitude() != null) {
                String gpsCoordinates = geocodeResult.getLongitude() + "," + geocodeResult.getLatitude();
                chargingStation.setGpsCoordinates(gpsCoordinates);
                log.info("设置GPS坐标: {}", gpsCoordinates);
            } else {
                log.warn("高德地图API未返回经纬度坐标");
                throw new RuntimeException("地址解析失败：未获取到经纬度坐标");
            }

            // 设置创建时间
            if (chargingStation.getCreatedTime() == null) {
                chargingStation.setCreatedTime(LocalDateTime.now());
            }

            int result = chargingStationMapper.addChargingStation(chargingStation);
            if (result > 0) {
                log.info("充电站添加成功, stationId: {}, stationName: {}, location: {}, gps: {}",
                        chargingStation.getStationId(), chargingStation.getStationName(),
                        chargingStation.getLocationAddress(), chargingStation.getGpsCoordinates());
            } else {
                log.error("充电站添加失败，数据库返回0行受影响");
                throw new RuntimeException("充电站添加失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("添加充电站失败, stationName: {}, location: {}",
                    chargingStation.getStationName(), chargingStation.getLocationAddress(), e);
            throw new RuntimeException("添加充电站失败: " + e.getMessage(), e);
        }
    }

    @Override
    public int updateChargingStation(ChargingStation chargingStation) {
        if (chargingStation == null) {
            log.warn("更新充电站失败：充电站对象为空");
            throw new IllegalArgumentException("充电站对象不能为空");
        }

        if (chargingStation.getStationId() == null || chargingStation.getStationId() <= 0) {
            log.warn("更新充电站失败：充电站ID无效, stationId: {}", chargingStation.getStationId());
            throw new IllegalArgumentException("充电站ID不能为空且必须大于0");
        }

        try {
            log.debug("开始更新充电站信息, stationId: {}", chargingStation.getStationId());

            // 验证充电站是否存在
            ChargingStation existingStation = chargingStationMapper
                    .getChargingStationById(chargingStation.getStationId());
            if (existingStation == null) {
                log.warn("更新充电站失败：充电站不存在, stationId: {}", chargingStation.getStationId());
                throw new RuntimeException("充电站不存在，stationId: " + chargingStation.getStationId());
            }

            int result = chargingStationMapper.updateChargingStation(chargingStation);
            if (result > 0) {
                log.info("充电站更新成功, stationId: {}", chargingStation.getStationId());
            } else {
                log.warn("充电站更新失败，数据库返回0行受影响, stationId: {}", chargingStation.getStationId());
                throw new RuntimeException("充电站更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新充电站失败, stationId: {}", chargingStation.getStationId(), e);
            throw new RuntimeException("更新充电站失败", e);
        }
    }

    @Override
    public int deleteChargingStation(Long stationId) {
        if (stationId == null || stationId <= 0) {
            log.warn("删除充电站失败：充电站ID无效, stationId: {}", stationId);
            throw new IllegalArgumentException("充电站ID不能为空且必须大于0");
        }

        try {
            log.debug("开始删除充电站, stationId: {}", stationId);

            // 验证充电站是否存在
            ChargingStation existingStation = chargingStationMapper.getChargingStationById(stationId);
            if (existingStation == null) {
                log.warn("删除充电站失败：充电站不存在, stationId: {}", stationId);
                throw new RuntimeException("充电站不存在，stationId: " + stationId);
            }

            // 检查充电站下是否有充电桩
            List<ChargingPile> chargingPiles = chargingPileMapper.getChargingPilesByStationId(stationId);
            if (!chargingPiles.isEmpty()) {
                log.warn("删除充电站失败：充电站下存在 {} 个充电桩，请先删除充电桩", chargingPiles.size());
                throw new RuntimeException("充电站下存在充电桩，请先删除充电桩");
            }

            int result = chargingStationMapper.deleteChargingStation(stationId);
            if (result > 0) {
                log.info("充电站删除成功, stationId: {}", stationId);
            } else {
                log.warn("充电站删除失败，数据库返回0行受影响, stationId: {}", stationId);
                throw new RuntimeException("充电站删除失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除充电站失败, stationId: {}", stationId, e);
            throw new RuntimeException("删除充电站失败", e);
        }
    }

    @Override
    public int updateChargingStationStatus(Long stationId, String status) {
        if (stationId == null || stationId <= 0) {
            log.warn("更新充电站状态失败：充电站ID无效, stationId: {}", stationId);
            throw new IllegalArgumentException("充电站ID不能为空且必须大于0");
        }

        if (status == null || status.trim().isEmpty()) {
            log.warn("更新充电站状态失败：状态参数无效, status: {}", status);
            throw new IllegalArgumentException("状态参数不能为空");
        }

        try {
            log.debug("开始更新充电站状态, stationId: {}, status: {}", stationId, status);

            // 验证充电站是否存在
            ChargingStation existingStation = chargingStationMapper.getChargingStationById(stationId);
            if (existingStation == null) {
                log.warn("更新充电站状态失败：充电站不存在, stationId: {}", stationId);
                throw new RuntimeException("充电站不存在，stationId: " + stationId);
            }

            int result = chargingStationMapper.updateChargingStationStatus(stationId, status);
            if (result > 0) {
                log.info("充电站状态更新成功, stationId: {}, status: {}", stationId, status);
            } else {
                log.warn("充电站状态更新失败，数据库返回0行受影响, stationId: {}", stationId);
                throw new RuntimeException("充电站状态更新失败");
            }
            return result;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新充电站状态失败, stationId: {}, status: {}", stationId, status, e);
            throw new RuntimeException("更新充电站状态失败", e);
        }
    }

    @Override
    public PageResult<ChargingStation> getChargingStationsByPage(Integer currentPage, Integer pageSize, String stationType, String status) {
        // 参数验证
        if (currentPage == null || currentPage < 1) {
            currentPage = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        
        // 限制最大页大小
        if (pageSize > 100) {
            pageSize = 100;
        }
        
        try {
            log.info("分页查询充电站, currentPage: {}, pageSize: {}, stationType: {}, status: {}", 
                    currentPage, pageSize, stationType, status);
            
            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;
            
            // 查询数据
            List<ChargingStation> stations = chargingStationMapper.getChargingStationsByPage(
                    offset, pageSize, stationType, status);
            
            // 查询总数
            long total = chargingStationMapper.countChargingStations(stationType, status);
            
            // 计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            
            // 构建分页结果
            PageResult<ChargingStation> pageResult = new PageResult<>();
            pageResult.setCurrentPage(currentPage);
            pageResult.setPageSize(pageSize);
            pageResult.setTotal(total);
            pageResult.setTotalPages(totalPages);
            pageResult.setList(stations);
            
            log.info("分页查询充电站成功, currentPage: {}, pageSize: {}, total: {}", 
                    currentPage, pageSize, total);
            return pageResult;
        } catch (Exception e) {
            log.error("分页查询充电站失败, currentPage: {}, pageSize: {}, stationType: {}, status: {}", 
                    currentPage, pageSize, stationType, status, e);
            throw new RuntimeException("分页查询充电站失败: " + e.getMessage());
        }
    }

    @Override
    public List<ChargingStation> findNearbyStations(Double latitude, Double longitude, Double radius) {
        // 参数验证
        if (latitude == null || longitude == null) {
            log.warn("查询附近充电站失败：坐标参数不能为空");
            throw new IllegalArgumentException("纬度和经度不能为空");
        }

        // 验证坐标范围
        if (latitude < -90 || latitude > 90) {
            log.warn("查询附近充电站失败：纬度超出有效范围, latitude: {}", latitude);
            throw new IllegalArgumentException("纬度必须在-90到90之间");
        }
        if (longitude < -180 || longitude > 180) {
            log.warn("查询附近充电站失败：经度超出有效范围, longitude: {}", longitude);
            throw new IllegalArgumentException("经度必须在-180到180之间");
        }

        // 设置默认搜索半径（5公里）
        if (radius == null || radius <= 0) {
            radius = 5.0;
            log.debug("使用默认搜索半径: {} 公里", radius);
        }

        // 限制最大搜索半径（50公里）
        if (radius > 50) {
            log.warn("搜索半径超出最大限制，已调整为50公里, 原始半径: {}", radius);
            radius = 50.0;
        }

        try {
            log.info("查询附近充电站, 中心点: ({}, {}), 半径: {} 公里", latitude, longitude, radius);
            List<ChargingStation> stations = chargingStationMapper.findNearbyStations(latitude, longitude, radius);
            log.info("找到 {} 个附近的充电站", stations.size());
            return stations;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("查询附近充电站失败, 中心点: ({}, {}), 半径: {} 公里", latitude, longitude, radius, e);
            throw new RuntimeException("查询附近充电站失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ChargingStation> searchChargingStations(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            log.warn("搜索充电站失败：搜索关键词为空");
            throw new IllegalArgumentException("搜索关键词不能为空");
        }

        try {
            keyword = keyword.trim();
            log.info("搜索充电站, 关键词: {}", keyword);
            List<ChargingStation> stations = chargingStationMapper.searchChargingStations(keyword);
            log.info("搜索完成，找到 {} 个匹配的充电站", stations.size());
            return stations;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("搜索充电站失败, 关键词: {}", keyword, e);
            throw new RuntimeException("搜索充电站失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ChargingStation> searchChargingStationsWithLimit(String keyword, Integer limit) {
        try {
            // 如果limit为空，默认10
            if (limit == null || limit <= 0) {
                limit = 10;
            }
            
            // 如果keyword为空，返回所有站点（限制数量）
            if (keyword == null || keyword.trim().isEmpty()) {
                log.info("获取站点列表（用于下拉框）, limit: {}", limit);
                // 使用空字符串搜索，会匹配所有站点
                List<ChargingStation> stations = chargingStationMapper.searchChargingStationsWithLimit("", limit);
                log.info("获取完成，返回 {} 个站点", stations.size());
                return stations;
            }
            
            keyword = keyword.trim();
            log.info("搜索充电站（用于下拉框）, 关键词: {}, limit: {}", keyword, limit);
            List<ChargingStation> stations = chargingStationMapper.searchChargingStationsWithLimit(keyword, limit);
            log.info("搜索完成，找到 {} 个匹配的充电站", stations.size());
            return stations;
        } catch (Exception e) {
            log.error("搜索充电站失败, 关键词: {}, limit: {}", keyword, limit, e);
            throw new RuntimeException("搜索充电站失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ChargingStation> searchStationsForSelect(String keyword) {
        // 调用 searchChargingStationsWithLimit，固定 limit 为 10
        return searchChargingStationsWithLimit(keyword, 10);
    }
}