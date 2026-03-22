package com.chargelink.chargelink.mapper;

import java.util.List;
import com.chargelink.chargelink.domain.Slot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SlotMapper {
    
    List<Slot> getAllSlots();
    
    Slot getSlotById(Long slotId);
    
    List<Slot> getSlotsByCabinetId(Long cabinetId);
    
    Slot getSlotByCabinetIdAndNumber(@Param("cabinetId") Long cabinetId, @Param("slotNumber") Integer slotNumber);
    
    int addSlot(Slot slot);
    
    int updateSlot(Slot slot);
    
    int deleteSlot(Long slotId);
    
    int deleteSlotsByCabinetId(Long cabinetId);
    
    int updateSlotStatus(@Param("slotId") Long slotId, @Param("slotStatus") String slotStatus);
    
    int updateDoorLockStatus(@Param("slotId") Long slotId, @Param("doorLockStatus") String doorLockStatus);
    
    int countSlotsByCabinetIdAndStatus(@Param("cabinetId") Long cabinetId, @Param("slotStatus") String slotStatus);
}