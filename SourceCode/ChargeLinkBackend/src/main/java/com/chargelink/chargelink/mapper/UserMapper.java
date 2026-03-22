package com.chargelink.chargelink.mapper;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.chargelink.chargelink.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    
    List<User> getAllUsers();
    
    User getUserById(Long userId);
    
    User getUserByPhoneNumber(String phoneNumber);
    
    List<User> getUsersByMembershipLevel(String membershipLevel);
    
    List<User> getUsersByAccountStatus(String accountStatus);
    
    int addUser(User user);
    
    int updateUser(User user);
    
    int deleteUser(Long userId);
    
    int updateUserStatus(@Param("userId") Long userId, @Param("accountStatus") String accountStatus);
    
    int updateUserPoints(@Param("userId") Long userId, @Param("points") BigDecimal points);
    
    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);
    
    int incrementSwapCount(@Param("userId") Long userId);
    
    int addChargingKwh(@Param("userId") Long userId, @Param("kwh") BigDecimal kwh);
    
    int updateMembershipLevel(@Param("userId") Long userId, @Param("membershipLevel") String membershipLevel);
    
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);
    
    int updatePasswordByPhoneNumber(@Param("phoneNumber") String phoneNumber, @Param("passwordHash") String passwordHash);
    
    int updateNickname(@Param("userId") Long userId, @Param("nickname") String nickname);
    
    int updatePhoneNumber(@Param("userId") Long userId, @Param("phoneNumber") String phoneNumber);
    
    int updateEmail(@Param("userId") Long userId, @Param("email") String email);

  int updateAvatar(@Param("userId") Long userId, @Param("avatarUrl") String avatarUrl);

    int countUsersByStatus(String accountStatus);
    
    List<User> getUsersByRegistrationDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * 分页查询用户
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 用户列表
     */
    List<User> getUsersByPage(@Param("offset") int offset, @Param("limit") int limit);
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    Long countAllUsers();

    /**
     * 根据会员等级分页查询用户
     * @param membershipLevel 会员等级
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 用户列表
     */
    List<User> getUsersByMembershipLevelByPage(@Param("membershipLevel") String membershipLevel, @Param("offset") int offset, @Param("limit") int limit);

    /**
     * 根据会员等级统计用户总数
     * @param membershipLevel 会员等级
     * @return 用户总数
     */
    Long countUsersByMembershipLevel(@Param("membershipLevel") String membershipLevel);
}