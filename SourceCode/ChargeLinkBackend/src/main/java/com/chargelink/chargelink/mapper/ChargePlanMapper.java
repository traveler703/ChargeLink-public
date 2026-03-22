package com.chargelink.chargelink.mapper;

import com.chargelink.chargelink.domain.ChargePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChargePlanMapper {

    int insertChargePlan(ChargePlan chargePlan);

    ChargePlan getChargePlanById(Long planId);

    List<ChargePlan> getChargePlansByCondition(
            @Param("planName") String planName,
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize);

    Long countChargePlansByCondition(
            @Param("planName") String planName,
            @Param("status") String status);

    int updateChargePlan(ChargePlan chargePlan);

    int deleteChargePlan(Long planId);
}

