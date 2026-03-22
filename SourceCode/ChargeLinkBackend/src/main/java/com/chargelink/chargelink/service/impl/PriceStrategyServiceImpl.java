package com.chargelink.chargelink.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chargelink.chargelink.domain.PriceStrategy;
import com.chargelink.chargelink.mapper.PriceStrategyMapper;
import com.chargelink.chargelink.mapper.RegionalManagerMapper;
import com.chargelink.chargelink.service.PriceStrategyService;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class PriceStrategyServiceImpl implements PriceStrategyService {
    
    @Autowired
    private PriceStrategyMapper priceStrategyMapper;
    
    @Autowired
    private RegionalManagerMapper regionalManagerMapper;

    @Override
    public List<PriceStrategy> getAllPriceStrategies() {
        try {
            log.info("获取所有计费策略");
            return priceStrategyMapper.getAllPriceStrategies();
        } catch (Exception e) {
            log.error("获取计费策略列表失败", e);
            throw new RuntimeException("获取计费策略列表失败: " + e.getMessage());
        }
    }

    @Override
    public PriceStrategy getPriceStrategyById(Long policyId) {
        try {
            log.info("根据ID获取计费策略, policyId: {}", policyId);
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            
            PriceStrategy priceStrategy = priceStrategyMapper.getPriceStrategyById(policyId);
            if (priceStrategy == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            return priceStrategy;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取计费策略失败, policyId: {}", policyId, e);
            throw new RuntimeException("获取计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesByAdminId(Long adminId) {
        try {
            log.info("根据管理员ID获取计费策略, adminId: {}", adminId);
            if (adminId == null || adminId <= 0) {
                throw new IllegalArgumentException("管理员ID不能为空或小于等于0");
            }
            
            // 验证管理员是否存在
            if (regionalManagerMapper.getRegionalManagerById(adminId) == null) {
                throw new RuntimeException("管理员不存在，adminId: " + adminId);
            }
            
            return priceStrategyMapper.getPriceStrategiesByAdminId(adminId);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据管理员ID获取计费策略失败, adminId: {}", adminId, e);
            throw new RuntimeException("获取计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesByResourceType(String applicableResource) {
        try {
            log.info("根据资源类型获取计费策略, applicableResource: {}", applicableResource);
            if (applicableResource == null || applicableResource.trim().isEmpty()) {
                throw new IllegalArgumentException("资源类型不能为空");
            }
            
            return priceStrategyMapper.getPriceStrategiesByResourceType(applicableResource);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据资源类型获取计费策略失败, applicableResource: {}", applicableResource, e);
            throw new RuntimeException("获取计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesByStatus(String status) {
        try {
            log.info("根据状态获取计费策略, status: {}", status);
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            return priceStrategyMapper.getPriceStrategiesByStatus(status);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据状态获取计费策略失败, status: {}", status, e);
            throw new RuntimeException("获取计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getDefaultPriceStrategies() {
        try {
            log.info("获取所有默认计费策略");
            return priceStrategyMapper.getDefaultPriceStrategies();
        } catch (Exception e) {
            log.error("获取默认计费策略失败", e);
            throw new RuntimeException("获取默认计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getActivePriceStrategies() {
        try {
            log.info("获取所有活跃计费策略");
            return priceStrategyMapper.getActivePriceStrategies();
        } catch (Exception e) {
            log.error("获取活跃计费策略失败", e);
            throw new RuntimeException("获取活跃计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getExpiredPriceStrategies() {
        try {
            log.info("获取已过期的计费策略");
            return priceStrategyMapper.getExpiredPriceStrategies();
        } catch (Exception e) {
            log.error("获取已过期计费策略失败", e);
            throw new RuntimeException("获取已过期计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        try {
            log.info("根据时间范围获取计费策略, startTime: {}, endTime: {}", startTime, endTime);
            if (startTime == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endTime == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startTime.isAfter(endTime)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return priceStrategyMapper.getPriceStrategiesByTimeRange(startTime, endTime);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据时间范围获取计费策略失败, startTime: {}, endTime: {}", startTime, endTime, e);
            throw new RuntimeException("获取计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesExpiringSoon(int days) {
        try {
            log.info("获取即将过期的计费策略, days: {}", days);
            if (days <= 0) {
                throw new IllegalArgumentException("天数必须大于0");
            }
            
            return priceStrategyMapper.getPriceStrategiesExpiringSoon(days);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取即将过期的计费策略失败, days: {}", days, e);
            throw new RuntimeException("获取即将过期的计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public PriceStrategy getDefaultPriceStrategyByResource(String applicableResource) {
        try {
            log.info("获取资源的默认计费策略, applicableResource: {}", applicableResource);
            if (applicableResource == null || applicableResource.trim().isEmpty()) {
                throw new IllegalArgumentException("资源类型不能为空");
            }
            
            PriceStrategy priceStrategy = priceStrategyMapper.getDefaultPriceStrategyByResource(applicableResource);
            if (priceStrategy == null) {
                throw new RuntimeException("该资源类型没有默认计费策略");
            }
            return priceStrategy;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取默认计费策略失败, applicableResource: {}", applicableResource, e);
            throw new RuntimeException("获取默认计费策略失败: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getApplicablePriceStrategies(String applicableResource, LocalDateTime currentTime) {
        try {
            log.info("获取适用的计费策略, applicableResource: {}, currentTime: {}", applicableResource, currentTime);
            if (applicableResource == null || applicableResource.trim().isEmpty()) {
                throw new IllegalArgumentException("资源类型不能为空");
            }
            
            LocalDateTime time = currentTime != null ? currentTime : LocalDateTime.now();
            
            return priceStrategyMapper.getApplicablePriceStrategies(applicableResource, time);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取适用的计费策略失败, applicableResource: {}", applicableResource, e);
            throw new RuntimeException("获取适用的计费策略失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addPriceStrategy(PriceStrategy priceStrategy) {
        try {
            log.info("添加计费策略, policyName: {}, applicableResource: {}, type: {}", 
                    priceStrategy.getPolicyName(), priceStrategy.getApplicableResource(), priceStrategy.getType());
            
            // 先验证type字段（必须在最前面验证）
            String type = priceStrategy.getType();
            if (type == null || type.trim().isEmpty()) {
                log.error("type字段为空, priceStrategy: {}", priceStrategy);
                throw new IllegalArgumentException("策略类型(type)不能为空，必须是: default, city, district 之一");
            }
            
            // 验证type值
            Set<String> validTypes = new HashSet<>();
            validTypes.add("default");
            validTypes.add("city");
            validTypes.add("district");
            if (!validTypes.contains(type.trim())) {
                throw new IllegalArgumentException("策略类型无效，必须是: default, city, district 之一");
            }
            
            // 强制设置为充电桩策略
            priceStrategy.setApplicableResource("charging_pile");
            
            // 参数验证（在type验证之后）
            validatePriceStrategy(priceStrategy);
            
            // 重新获取type（trim处理）
            type = type.trim();
            
            // 设置默认值
            if (priceStrategy.getStatus() == null) {
                priceStrategy.setStatus("active");
            }
            if (priceStrategy.getIsDefault() == null) {
                priceStrategy.setIsDefault(Boolean.FALSE);
            }
            
            // 设置创建时间（使用应用程序所在时区的当前时间）
            LocalDateTime now = LocalDateTime.now();
            if (priceStrategy.getCreatedTime() == null) {
                priceStrategy.setCreatedTime(now);
            }
            
            // 默认创建即生效：如果用户没有指定生效时间，设置为当前时间
            if (priceStrategy.getEffectiveDate() == null) {
                priceStrategy.setEffectiveDate(now);
            }
            
            // 根据type进行唯一性检查和位置验证
            LocalDateTime currentTime = now;
            if ("default".equals(type)) {
                // default类型：只能有一个，且不限制位置（province、city、district都应为空）
                if (priceStrategy.getProvince() != null && !priceStrategy.getProvince().trim().isEmpty()) {
                    throw new IllegalArgumentException("default类型的策略，province必须为空");
                }
                if (priceStrategy.getCity() != null && !priceStrategy.getCity().trim().isEmpty()) {
                    throw new IllegalArgumentException("default类型的策略，city必须为空");
                }
                if (priceStrategy.getDistrict() != null && !priceStrategy.getDistrict().trim().isEmpty()) {
                    throw new IllegalArgumentException("default类型的策略，district必须为空");
                }
                
                // 检查是否已存在default类型的策略
                PriceStrategy existingDefault = priceStrategyMapper.getDefaultStrategy("charging_pile", currentTime);
                if (existingDefault != null) {
                    throw new RuntimeException("已存在默认策略，只能有一个默认类型的策略");
                }
                
            } else if ("city".equals(type)) {
                // city类型：该省市只能有一个，必须提供province和city
                if (priceStrategy.getProvince() == null || priceStrategy.getProvince().trim().isEmpty()) {
                    throw new IllegalArgumentException("城市类型的策略，省份不能为空");
                }
                if (priceStrategy.getCity() == null || priceStrategy.getCity().trim().isEmpty()) {
                    throw new IllegalArgumentException("城市类型的策略，城市不能为空");
                }
                
                // 检查该省市是否已存在city类型的策略
                PriceStrategy existingCity = priceStrategyMapper.getCityStrategy(
                        "charging_pile", 
                        priceStrategy.getProvince(), 
                        priceStrategy.getCity(), 
                        currentTime
                );
                if (existingCity != null) {
                    throw new RuntimeException(String.format(
                            "该省市已存在城市策略，省份为%s, 城市为%s，每个省市只能有一个城市类型的策略",
                            priceStrategy.getProvince(), priceStrategy.getCity()
                    ));
                }
                
            } else if ("district".equals(type)) {
                // district类型：该省市区只能有一个，必须提供province、city和district
                if (priceStrategy.getProvince() == null || priceStrategy.getProvince().trim().isEmpty()) {
                    throw new IllegalArgumentException("区县类型的策略，省份不能为空");
                }
                if (priceStrategy.getCity() == null || priceStrategy.getCity().trim().isEmpty()) {
                    throw new IllegalArgumentException("区县类型的策略，市区不能为空");
                }
                if (priceStrategy.getDistrict() == null || priceStrategy.getDistrict().trim().isEmpty()) {
                    throw new IllegalArgumentException("区县类型的策略，区县不能为空");
                }
                
                // 检查该省市区是否已存在district类型的策略
                PriceStrategy existingDistrict = priceStrategyMapper.getDistrictStrategy(
                        "charging_pile", 
                        priceStrategy.getProvince(), 
                        priceStrategy.getCity(), 
                        priceStrategy.getDistrict(), 
                        currentTime
                );
                if (existingDistrict != null) {
                    throw new RuntimeException(String.format(
                            "该省市区已存在区县策略，省份为%s, 城市为%s, 区县为%s，每个省市区只能有一个区县类型的策略",
                            priceStrategy.getProvince(), priceStrategy.getCity(), priceStrategy.getDistrict()
                    ));
                }
            }
            
            int result = priceStrategyMapper.addPriceStrategy(priceStrategy);
            log.info("计费策略添加成功, policyId: {}, type: {}", priceStrategy.getPolicyId(), type);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("策略参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加计费策略失败: {}", priceStrategy, e);
            throw new RuntimeException("添加计费策略失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updatePriceStrategy(PriceStrategy priceStrategy) {
        try {
            log.info("更新计费策略, policyId: {}", priceStrategy.getPolicyId());
            
            // 参数验证
            validatePriceStrategy(priceStrategy);
            
            // 验证策略是否存在
            PriceStrategy existing = priceStrategyMapper.getPriceStrategyById(priceStrategy.getPolicyId());
            if (existing == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + priceStrategy.getPolicyId());
            }
            
            // 验证策略名称是否已存在（排除当前策略）
            if (priceStrategyMapper.isPolicyNameExists(priceStrategy.getPolicyName(), priceStrategy.getPolicyId())) {
                throw new RuntimeException("策略名称已存在: " + priceStrategy.getPolicyName());
            }
            
            int result = priceStrategyMapper.updatePriceStrategy(priceStrategy);
            log.info("计费策略更新成功, policyId: {}", priceStrategy.getPolicyId());
            return result;
        } catch (Exception e) {
            log.error("更新计费策略失败, policyId: {}", priceStrategy.getPolicyId(), e);
            throw new RuntimeException("更新计费策略失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deletePriceStrategy(Long policyId) {
        try {
            log.info("删除计费策略, policyId: {}", policyId);
            
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            
            // 验证策略是否存在
            PriceStrategy existing = priceStrategyMapper.getPriceStrategyById(policyId);
            if (existing == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            
            int result = priceStrategyMapper.deletePriceStrategy(policyId);
            log.info("计费策略删除成功, policyId: {}", policyId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除计费策略失败, policyId: {}", policyId, e);
            throw new RuntimeException("删除计费策略失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updatePriceStrategyStatus(Long policyId, String status) {
        try {
            log.info("更新计费策略状态, policyId: {}, status: {}", policyId, status);
            
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            // 验证策略是否存在
            PriceStrategy existing = priceStrategyMapper.getPriceStrategyById(policyId);
            if (existing == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            
            int result = priceStrategyMapper.updatePriceStrategyStatus(policyId, status);
            log.info("计费策略状态更新成功, policyId: {}, status: {}", policyId, status);
            return result;
        } catch (Exception e) {
            log.error("更新计费策略状态失败, policyId: {}, status: {}", policyId, status, e);
            throw new RuntimeException("更新计费策略状态失败: " + e.getMessage());
        }
    }

    @Override
    public int stopPriceStrategy(Long policyId) {
        try {
            log.info("停止计费策略, policyId: {}", policyId);
            
            if (policyId == null || policyId <= 0) {
                throw new IllegalArgumentException("策略ID不能为空或小于等于0");
            }
            
            // 验证策略是否存在
            PriceStrategy existing = priceStrategyMapper.getPriceStrategyById(policyId);
            if (existing == null) {
                throw new RuntimeException("计费策略不存在，policyId: " + policyId);
            }
            
            // 设置失效时间为当前时间
            LocalDateTime expiryDate = LocalDateTime.now();
            
            int result = priceStrategyMapper.stopPriceStrategy(policyId, "inactive", expiryDate);
            log.info("计费策略停止成功, policyId: {}, expiryDate: {}", policyId, expiryDate);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("停止计费策略失败, policyId: {}", policyId, e);
            throw new RuntimeException("停止计费策略失败: " + e.getMessage());
        }
    }


    @Override
    @Transactional
    public int expirePriceStrategies(LocalDateTime currentTime) {
        try {
            log.info("过期计费策略处理, currentTime: {}", currentTime);
            
            LocalDateTime time = currentTime != null ? currentTime : LocalDateTime.now();
            
            int result = priceStrategyMapper.expirePriceStrategies(time);
            log.info("过期计费策略处理完成, 过期数量: {}", result);
            return result;
        } catch (Exception e) {
            log.error("过期计费策略处理失败", e);
            throw new RuntimeException("过期计费策略处理失败: " + e.getMessage());
        }
    }

    @Override
    public int countPriceStrategiesByStatus(String status) {
        try {
            log.info("统计计费策略数量, status: {}", status);
            
            if (status == null || status.trim().isEmpty()) {
                throw new IllegalArgumentException("状态不能为空");
            }
            
            return priceStrategyMapper.countPriceStrategiesByStatus(status);
        } catch (Exception e) {
            log.error("统计计费策略数量失败, status: {}", status, e);
            throw new RuntimeException("统计计费策略数量失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isPolicyNameExists(String policyName, Long excludePolicyId) {
        try {
            log.info("检查策略名称是否存在, policyName: {}", policyName);
            
            if (policyName == null || policyName.trim().isEmpty()) {
                throw new IllegalArgumentException("策略名称不能为空");
            }
            
            return priceStrategyMapper.isPolicyNameExists(policyName, excludePolicyId);
        } catch (Exception e) {
            log.error("检查策略名称是否存在失败, policyName: {}", policyName, e);
            throw new RuntimeException("检查策略名称是否存在失败: " + e.getMessage());
        }
    }

    @Override
    public boolean validatePriceStrategy(PriceStrategy priceStrategy) {
        try {
            if (priceStrategy == null) {
                throw new IllegalArgumentException("计费策略信息不能为空");
            }
            if (priceStrategy.getPolicyName() == null || priceStrategy.getPolicyName().trim().isEmpty()) {
                throw new IllegalArgumentException("策略名称不能为空");
            }
            if (priceStrategy.getApplicableResource() == null || priceStrategy.getApplicableResource().trim().isEmpty()) {
                throw new IllegalArgumentException("适用资源类型不能为空");
            }
            // province和city的验证根据type类型来决定，在addPriceStrategy中处理
            // 这里只做基本验证
            if (priceStrategy.getRuleDefinition() == null || priceStrategy.getRuleDefinition().trim().isEmpty()) {
                throw new IllegalArgumentException("规则定义不能为空");
            }
            
            // 验证策略类型（策略类型：default/city/district，表示适用范围）
            if (priceStrategy.getType() != null && !priceStrategy.getType().trim().isEmpty()) {
                Set<String> validTypes = new HashSet<>();
                validTypes.add("default");
                validTypes.add("city");
                validTypes.add("district");
                if (!validTypes.contains(priceStrategy.getType())) {
                    throw new IllegalArgumentException("策略类型无效，必须是: default, city, district 之一");
                }
            }
            
            // 验证时间逻辑
            if (priceStrategy.getEffectiveDate() != null && priceStrategy.getExpiryDate() != null) {
                if (priceStrategy.getEffectiveDate().isAfter(priceStrategy.getExpiryDate())) {
                    throw new IllegalArgumentException("生效时间不能晚于过期时间");
                }
            }
            
            // 验证规则定义 JSON 结构（根据资源类型进行不同的验证）
            validateRuleDefinition(priceStrategy.getRuleDefinition(), priceStrategy.getApplicableResource());
            
            return true;
        } catch (IllegalArgumentException e) {
            log.warn("计费策略验证失败: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * 验证规则定义 JSON 结构
     * 
     * 支持的三种策略类型：
     * 
     * 1. 标准定价策略（standard）：
     *    - 对于 charging_pile（充电桩）：
     *      {
     *        "type": "standard",
     *        "basePrice": 1.5,
     *        "peakPrice": 2.0,
     *        "peakHours": [{"start": "08:00", "end": "12:00"}]
     *      }
     *    - 对于 charging_cabinet（换电柜）：
     *      {
     *        "type": "standard",
     *        "hourlyPrice": 3.0
     *      }
     * 
     * 2. 月套餐定价策略（monthly）：
     * {
     *   "type": "monthly",
     *   "count": 0.9
     * }
     * 
     * 3. 次数定价策略（count）：
     * {
     *   "type": "count",
     *   "count": 3
     * }
     * 
     * @param ruleDefinition JSON 格式的规则定义字符串
     * @param applicableResource 适用资源类型（charging_pile 或 charging_cabinet）
     * @throws IllegalArgumentException 如果 JSON 格式或内容不符合要求
     */
    private void validateRuleDefinition(String ruleDefinition, String applicableResource) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> ruleMap = objectMapper.readValue(ruleDefinition, Map.class);
            
            // 验证 type 字段（必需）
            Object typeObj = ruleMap.get("type");
            if (typeObj == null) {
                throw new IllegalArgumentException("规则定义中必须包含 type 字段");
            }
            
            String ruleType = String.valueOf(typeObj);
            Set<String> validTypes = new HashSet<>();
            validTypes.add("standard");
            validTypes.add("monthly");
            validTypes.add("count");
            
            if (!validTypes.contains(ruleType)) {
                throw new IllegalArgumentException("规则类型无效，必须是: standard, monthly, count 之一");
            }
            
            // 注意：PriceStrategy.type（default/city/district）表示策略适用范围
            // ruleDefinition.type（standard/monthly/count）表示定价规则类型
            // 这两个是不同的概念，不需要进行比较验证
            
            // 根据类型进行不同的验证
            if ("standard".equals(ruleType)) {
                // 标准定价策略：根据资源类型使用不同的结构
                if ("charging_pile".equals(applicableResource)) {
                    // 充电桩：必须包含 basePrice, peakPrice, peakHours
                    Object basePriceObj = ruleMap.get("basePrice");
                    if (basePriceObj == null) {
                        throw new IllegalArgumentException("charging_pile 的 standard 类型必须包含 basePrice 字段");
                    }
                    
                    double basePrice;
                    if (basePriceObj instanceof Number) {
                        basePrice = ((Number) basePriceObj).doubleValue();
                    } else if (basePriceObj instanceof String) {
                        basePrice = Double.parseDouble((String) basePriceObj);
                    } else {
                        throw new IllegalArgumentException("basePrice 必须是数字类型");
                    }
                    
                    if (basePrice <= 0) {
                        throw new IllegalArgumentException("basePrice 必须大于 0");
                    }
                    
                    Object peakPriceObj = ruleMap.get("peakPrice");
                    if (peakPriceObj == null) {
                        throw new IllegalArgumentException("charging_pile 的 standard 类型必须包含 peakPrice 字段");
                    }
                    
                    double peakPrice;
                    if (peakPriceObj instanceof Number) {
                        peakPrice = ((Number) peakPriceObj).doubleValue();
                    } else if (peakPriceObj instanceof String) {
                        peakPrice = Double.parseDouble((String) peakPriceObj);
                    } else {
                        throw new IllegalArgumentException("peakPrice 必须是数字类型");
                    }
                    
                    if (peakPrice <= 0) {
                        throw new IllegalArgumentException("peakPrice 必须大于 0");
                    }
                    
                    if (peakPrice < basePrice) {
                        throw new IllegalArgumentException("peakPrice 应该大于等于 basePrice");
                    }
                    
                    // 验证高峰时段
                    @SuppressWarnings("unchecked")
                    List<Map<String, String>> peakHours = (List<Map<String, String>>) ruleMap.get("peakHours");
                    if (peakHours == null || peakHours.isEmpty()) {
                        throw new IllegalArgumentException("charging_pile 的 standard 类型必须包含 peakHours 数组，且至少包含一个时段");
                    }
                    
                    for (Map<String, String> hourRange : peakHours) {
                        String start = hourRange.get("start");
                        String end = hourRange.get("end");
                        
                        if (start == null || end == null) {
                            throw new IllegalArgumentException("peakHours 中的每个时段必须包含 start 和 end 字段");
                        }
                        
                        // 验证时间格式 (HH:mm)
                        if (!start.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                            throw new IllegalArgumentException("peakHours 中的 start 时间格式错误，必须是 HH:mm 格式，例如: 08:00");
                        }
                        if (!end.matches("^([0-1]?[0-9]|2[0-3]):[0-5][0-9]$")) {
                            throw new IllegalArgumentException("peakHours 中的 end 时间格式错误，必须是 HH:mm 格式，例如: 22:00");
                        }
                    }
                } else if ("charging_cabinet".equals(applicableResource)) {
                    // 换电柜：只需包含 hourlyPrice（每小时价格）
                    Object hourlyPriceObj = ruleMap.get("hourlyPrice");
                    if (hourlyPriceObj == null) {
                        throw new IllegalArgumentException("charging_cabinet 的 standard 类型必须包含 hourlyPrice 字段");
                    }
                    
                    double hourlyPrice;
                    if (hourlyPriceObj instanceof Number) {
                        hourlyPrice = ((Number) hourlyPriceObj).doubleValue();
                    } else if (hourlyPriceObj instanceof String) {
                        hourlyPrice = Double.parseDouble((String) hourlyPriceObj);
                    } else {
                        throw new IllegalArgumentException("hourlyPrice 必须是数字类型");
                    }
                    
                    if (hourlyPrice <= 0) {
                        throw new IllegalArgumentException("hourlyPrice 必须大于 0");
                    }
                } else {
                    throw new IllegalArgumentException("不支持的资源类型: " + applicableResource + "，standard 策略仅支持 charging_pile 或 charging_cabinet");
                }
                
            } else if ("monthly".equals(ruleType)) {
                // 月套餐定价策略：只需包含 count（折扣比例）
                Object countObj = ruleMap.get("count");
                if (countObj == null) {
                    throw new IllegalArgumentException("monthly 类型必须包含 count 字段");
                }
                
                double count;
                if (countObj instanceof Number) {
                    count = ((Number) countObj).doubleValue();
                } else if (countObj instanceof String) {
                    count = Double.parseDouble((String) countObj);
                } else {
                    throw new IllegalArgumentException("count 必须是数字类型");
                }
                
                if (count <= 0 || count >= 1) {
                    throw new IllegalArgumentException("monthly 类型的 count 必须在 (0, 1) 范围内，表示折扣比例（例如: 0.9 表示9折）");
                }
                
            } else if ("count".equals(ruleType)) {
                // 次数定价策略：只需包含 count（次数）
                Object countObj = ruleMap.get("count");
                if (countObj == null) {
                    throw new IllegalArgumentException("count 类型必须包含 count 字段");
                }
                
                int count;
                if (countObj instanceof Number) {
                    count = ((Number) countObj).intValue();
                } else if (countObj instanceof String) {
                    count = Integer.parseInt((String) countObj);
                } else {
                    throw new IllegalArgumentException("count 必须是整数类型");
                }
                
                if (count <= 0) {
                    throw new IllegalArgumentException("count 类型的 count 必须大于 0");
                }
            }
            
            log.debug("规则定义验证通过: {}", ruleDefinition);
            
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException("规则定义 JSON 格式错误: " + e.getMessage());
        } catch (Exception e) {
            throw new IllegalArgumentException("验证规则定义时发生错误: " + e.getMessage());
        }
    }

    @Override
    public List<PriceStrategy> getPriceStrategiesByFilters(String applicableResource, String type, 
                                                             String province, String city, String district) {
        try {
            log.info("根据条件筛选价格策略, applicableResource: {}, type: {}, province: {}, city: {}, district: {}", 
                    applicableResource, type, province, city, district);
            
            // 如果applicableResource为空，设置为charging_pile（默认）
            if (applicableResource == null || applicableResource.trim().isEmpty()) {
                applicableResource = "charging_pile";
            }
            
            return priceStrategyMapper.getPriceStrategiesByFilters(applicableResource, type, province, city, district);
        } catch (Exception e) {
            log.error("根据条件筛选价格策略失败", e);
            throw new RuntimeException("根据条件筛选价格策略失败: " + e.getMessage());
        }
    }
}