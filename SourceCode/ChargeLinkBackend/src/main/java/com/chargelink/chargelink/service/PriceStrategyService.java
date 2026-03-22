package com.chargelink.chargelink.service;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.PriceStrategy;

public interface PriceStrategyService {

    List<PriceStrategy> getAllPriceStrategies();

    PriceStrategy getPriceStrategyById(Long policyId);

    List<PriceStrategy> getPriceStrategiesByAdminId(Long adminId);

    List<PriceStrategy> getPriceStrategiesByResourceType(String applicableResource);

    List<PriceStrategy> getPriceStrategiesByStatus(String status);

    List<PriceStrategy> getDefaultPriceStrategies();

    List<PriceStrategy> getActivePriceStrategies();

    List<PriceStrategy> getExpiredPriceStrategies();

    List<PriceStrategy> getPriceStrategiesByTimeRange(LocalDateTime startTime, LocalDateTime endTime);

    List<PriceStrategy> getPriceStrategiesExpiringSoon(int days);

    PriceStrategy getDefaultPriceStrategyByResource(String applicableResource);

    List<PriceStrategy> getApplicablePriceStrategies(String applicableResource, LocalDateTime currentTime);

    int addPriceStrategy(PriceStrategy priceStrategy);

    int updatePriceStrategy(PriceStrategy priceStrategy);

    int deletePriceStrategy(Long policyId);

    int updatePriceStrategyStatus(Long policyId, String status);

    /**
     * 停止计费策略
     * 设置策略状态为inactive，并记录失效时间为当前时间
     * @param policyId 策略ID
     * @return 更新结果
     */
    int stopPriceStrategy(Long policyId);

    int expirePriceStrategies(LocalDateTime currentTime);

    int countPriceStrategiesByStatus(String status);

    boolean isPolicyNameExists(String policyName, Long excludePolicyId);

    boolean validatePriceStrategy(PriceStrategy priceStrategy);

    /**
     * 根据多个条件筛选价格策略
     * @param applicableResource 适用资源类型
     * @param type 策略类型（default/city/district）
     * @param province 省份
     * @param city 城市
     * @param district 区县
     * @return 符合条件的策略列表
     */
    List<PriceStrategy> getPriceStrategiesByFilters(String applicableResource, String type, 
                                                      String province, String city, String district);
}