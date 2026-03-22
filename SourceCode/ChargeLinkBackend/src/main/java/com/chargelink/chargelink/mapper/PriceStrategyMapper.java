package com.chargelink.chargelink.mapper;

import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.PriceStrategy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PriceStrategyMapper {
    
    List<PriceStrategy> getAllPriceStrategies();
    
    PriceStrategy getPriceStrategyById(Long policyId);
    
    List<PriceStrategy> getPriceStrategiesByAdminId(Long adminId);
    
    List<PriceStrategy> getPriceStrategiesByResourceType(String applicableResource);
    
    List<PriceStrategy> getPriceStrategiesByStatus(String status);
    
    List<PriceStrategy> getDefaultPriceStrategies();
    
    List<PriceStrategy> getActivePriceStrategies();
    
    List<PriceStrategy> getExpiredPriceStrategies();
    
    List<PriceStrategy> getPriceStrategiesByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    List<PriceStrategy> getPriceStrategiesExpiringSoon(@Param("days") int days);
    
    PriceStrategy getDefaultPriceStrategyByResource(@Param("applicableResource") String applicableResource);
    
    List<PriceStrategy> getApplicablePriceStrategies(@Param("applicableResource") String applicableResource, 
                                                    @Param("currentTime") LocalDateTime currentTime);
    
    int addPriceStrategy(PriceStrategy priceStrategy);
    
    int updatePriceStrategy(PriceStrategy priceStrategy);
    
    int deletePriceStrategy(Long policyId);
    
    int updatePriceStrategyStatus(@Param("policyId") Long policyId, @Param("status") String status);
    
    /**
     * 停止计费策略
     * @param policyId 策略ID
     * @param status 状态（inactive）
     * @param expiryDate 失效时间
     * @return 更新结果
     */
    int stopPriceStrategy(@Param("policyId") Long policyId, @Param("status") String status, @Param("expiryDate") LocalDateTime expiryDate);
    
    int expirePriceStrategies(@Param("currentTime") LocalDateTime currentTime);
    
    int countPriceStrategiesByStatus(String status);
    
    boolean isPolicyNameExists(@Param("policyName") String policyName, @Param("excludePolicyId") Long excludePolicyId);
    
    List<PriceStrategy> getActivePriceStrategiesByResourceAndType(@Param("applicableResource") String applicableResource, 
                                                                  @Param("type") String type);
    
    int deactivatePriceStrategiesAndSetExpiry(@Param("applicableResource") String applicableResource, 
                                              @Param("type") String type, 
                                              @Param("expiryDate") LocalDateTime expiryDate);
    
    PriceStrategy getStandardPriceStrategyByResource(@Param("applicableResource") String applicableResource, 
                                                     @Param("currentTime") LocalDateTime currentTime);

    int clearDefaultByCity(@Param("city") String city);

    PriceStrategy getStrategyByLocation(@Param("applicableResource") String applicableResource,
                                        @Param("province") String province,
                                        @Param("city") String city,
                                        @Param("district") String district,
                                        @Param("currentTime") LocalDateTime currentTime);

    PriceStrategy getCityDefaultStrategy(@Param("applicableResource") String applicableResource,
                                         @Param("province") String province,
                                         @Param("city") String city,
                                         @Param("currentTime") LocalDateTime currentTime);

    /**
     * 检查default类型的策略是否存在（只能有一个）
     */
    PriceStrategy getDefaultStrategy(@Param("applicableResource") String applicableResource,
                                      @Param("currentTime") LocalDateTime currentTime);

    /**
     * 检查city类型的策略是否存在（该省市只能有一个）
     */
    PriceStrategy getCityStrategy(@Param("applicableResource") String applicableResource,
                                  @Param("province") String province,
                                  @Param("city") String city,
                                  @Param("currentTime") LocalDateTime currentTime);

    /**
     * 检查district类型的策略是否存在（该省市区只能有一个）
     */
    PriceStrategy getDistrictStrategy(@Param("applicableResource") String applicableResource,
                                     @Param("province") String province,
                                     @Param("city") String city,
                                     @Param("district") String district,
                                     @Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据多个条件筛选价格策略
     * @param applicableResource 适用资源类型
     * @param type 策略类型（default/city/district）
     * @param province 省份
     * @param city 城市
     * @param district 区县
     * @return 符合条件的策略列表
     */
    List<PriceStrategy> getPriceStrategiesByFilters(@Param("applicableResource") String applicableResource,
                                                     @Param("type") String type,
                                                     @Param("province") String province,
                                                     @Param("city") String city,
                                                     @Param("district") String district);
}