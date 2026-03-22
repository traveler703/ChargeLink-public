package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.BatteryType;

public interface BatteryTypeService {

    List<BatteryType> getAllBatteryTypes();

    BatteryType getBatteryTypeById(Long id);

    int addBatteryType(BatteryType batteryType);

    int deleteBatteryType(Long id);
}

