package com.chargelink.chargelink.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.chargelink.chargelink.domain.User;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.DTO.UserDTO;

public interface UserService {

    List<User> getAllUsers();
    
    /**
     * 分页获取用户列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页结果
     */
    PageResult<UserDTO> getUsersByPage(Integer currentPage, Integer pageSize);

    User getUserById(Long userId);

    User getUserByPhoneNumber(String phoneNumber);

    /**
     * 根据ID获取用户DTO
     * @param userId 用户ID
     * @return 用户DTO
     */
    UserDTO getUserDTOById(Long userId);

    /**
     * 根据手机号获取用户DTO
     * @param phoneNumber 手机号
     * @return 用户DTO
     */
    UserDTO getUserDTOByPhoneNumber(String phoneNumber);

    List<User> getUsersByMembershipLevel(String membershipLevel);

    /**
     * 根据会员等级分页获取用户列表
     * @param currentPage 当前页码（从1开始）
     * @param pageSize 每页大小
     * @param membershipLevel 会员等级
     * @return 分页结果
     */
    PageResult<UserDTO> getUsersByMembershipLevelByPage(Integer currentPage, Integer pageSize, String membershipLevel);

    List<User> getUsersByAccountStatus(String accountStatus);

    int addUser(User user);

    int updateUser(User user);

    int deleteUser(Long userId);
    
    int updateUserStatus(Long userId, String accountStatus);
    
    int updateUserPoints(Long userId, BigDecimal points);
    
    int updateLastLoginTime(Long userId, LocalDateTime loginTime);
    
    int incrementSwapCount(Long userId);
    
    int addChargingKwh(Long userId, BigDecimal kwh);
    
    int updateMembershipLevel(Long userId, String membershipLevel);
    
    int updatePassword(Long userId, String passwordHash);
    
    int updateNickname(Long userId, String nickname);
    
    int updatePhoneNumber(Long userId, String phoneNumber);
    
    int updateEmail(Long userId, String email);

    int updateAvatar(Long userId, String avatarUrl);

    int updateUserProfile(Long userId, String nickname, String email, String avatarUrl);

    int countUsersByStatus(String accountStatus);
    
    List<User> getUsersByRegistrationDateRange(LocalDateTime startDate, LocalDateTime endDate);
    
    boolean registerUser(String phoneNumber, String password, String nickname);
    
    boolean loginUser(String phoneNumber, String password);
    
    boolean addPoints(Long userId, BigDecimal points);
    
    boolean deductPoints(Long userId, BigDecimal points);
    
    boolean validateUserCredentials(String phoneNumber, String password);
    
    /**
     * 忘记密码功能
     * @param phoneNumber 手机号
     * @param password 新密码
     * @return 是否成功
     */
    boolean forgotPassword(String phoneNumber, String password);
}