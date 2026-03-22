package com.chargelink.chargelink.service;

import java.util.List;
import com.chargelink.chargelink.domain.Slot;

public interface SlotService {

    List<Slot> getAllSlots();

    Slot getSlotById(Long slotId);

    List<Slot> getSlotsByCabinetId(Long cabinetId);

    Slot getSlotByCabinetIdAndNumber(Long cabinetId, Integer slotNumber);

    int addSlot(Slot slot);

    int updateSlot(Slot slot);

    int deleteSlot(Long slotId);
    
    int deleteSlotsByCabinetId(Long cabinetId);
    
    int updateSlotStatus(Long slotId, String slotStatus);
    
    int updateDoorLockStatus(Long slotId, String doorLockStatus);
    
    int countAvailableSlotsByCabinetId(Long cabinetId);
    
    Long getBatteryIdBySlotId(Long slotId);
}