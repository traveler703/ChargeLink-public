package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.BatteryType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BatteryTypeMapper {

    List<BatteryType> getAllBatteryTypes();

    BatteryType getBatteryTypeById(Long id);

    BatteryType getBatteryTypeByType(String type);

    int addBatteryType(BatteryType batteryType);

    int deleteBatteryType(Long id);
}

