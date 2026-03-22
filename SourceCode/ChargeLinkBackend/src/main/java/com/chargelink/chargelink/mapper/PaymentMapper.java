package com.chargelink.chargelink.mapper;

import com.chargelink.chargelink.domain.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PaymentMapper {

    int insertPayment(Payment payment);

    Payment getPaymentByRelatedIdAndType(@Param("relatedId") Long relatedId, @Param("type") String type);

    int updatePaymentAmount(@Param("paymentId") Long paymentId, @Param("amount") java.math.BigDecimal amount);

    int updatePaymentFinishInfo(@Param("paymentId") Long paymentId, 
                                 @Param("finishTime") java.time.LocalDateTime finishTime,
                                 @Param("paymentMethod") String paymentMethod);

    List<Payment> getPaymentsByUserId(@Param("userId") Long userId);

    List<Payment> getPaymentsByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);

    List<Payment> getPaymentsByUserIdAndAmount(@Param("userId") Long userId, @Param("isPaid") Boolean isPaid);
}






