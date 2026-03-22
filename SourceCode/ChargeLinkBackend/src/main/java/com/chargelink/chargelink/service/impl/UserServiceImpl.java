package com.chargelink.chargelink.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import com.chargelink.chargelink.domain.User;
import com.chargelink.chargelink.mapper.UserMapper;
import com.chargelink.chargelink.service.UserService;
import com.chargelink.chargelink.DTO.PageResult;
import com.chargelink.chargelink.DTO.UserDTO;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    // 手机号正则表达式
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    // 密码最小长度
    private static final int MIN_PASSWORD_LENGTH = 6;

    @Override
    public List<User> getAllUsers() {
        try {
            log.info("获取所有用户信息");
            return userMapper.getAllUsers();
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            throw new RuntimeException("获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<UserDTO> getUsersByPage(Integer currentPage, Integer pageSize) {
        try {
            log.info("分页获取用户列表, currentPage: {}, pageSize: {}", currentPage, pageSize);
            
            // 参数验证和默认值处理
            if (currentPage == null || currentPage < 1) {
                currentPage = 1;
            }
            if (pageSize == null || pageSize < 1) {
                pageSize = 10;
            }
            
            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;
            
            // 查询总数
            Long total = userMapper.countAllUsers();
            
            // 分页查询用户列表
            List<User> users = userMapper.getUsersByPage(offset, pageSize);
            
            // 转换为DTO
            List<UserDTO> userDTOs = users.stream().map(this::convertToUserDTO).collect(Collectors.toList());
            
            // 返回分页结果
            return new PageResult<>(userDTOs, total, currentPage, pageSize);
        } catch (Exception e) {
            log.error("分页获取用户列表失败, currentPage: {}, pageSize: {}", currentPage, pageSize, e);
            throw new RuntimeException("分页获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    public User getUserById(Long userId) {
        try {
            log.info("根据ID获取用户信息, userId: {}", userId);
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            User user = userMapper.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            return user;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户信息失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户信息失败: " + e.getMessage());
        }
    }

    @Override
    public User getUserByPhoneNumber(String phoneNumber) {
        try {
            log.info("根据手机号获取用户信息, phoneNumber: {}", phoneNumber);
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("手机号格式不正确");
            }
            
            User user = userMapper.getUserByPhoneNumber(phoneNumber);
            if (user == null) {
                throw new RuntimeException("用户不存在，phoneNumber: " + phoneNumber);
            }
            return user;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取用户信息失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("获取用户信息失败: " + e.getMessage());
        }
    }

    @Override
    public UserDTO getUserDTOById(Long userId) {
        try {
            log.info("根据ID获取用户DTO, userId: {}", userId);
            User user = getUserById(userId);
            return convertToUserDTO(user);
        } catch (Exception e) {
            log.error("获取用户DTO失败, userId: {}", userId, e);
            throw new RuntimeException("获取用户DTO失败: " + e.getMessage());
        }
    }

    @Override
    public UserDTO getUserDTOByPhoneNumber(String phoneNumber) {
        try {
            log.info("根据手机号获取用户DTO, phoneNumber: {}", phoneNumber);
            User user = getUserByPhoneNumber(phoneNumber);
            return convertToUserDTO(user);
        } catch (Exception e) {
            log.error("获取用户DTO失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("获取用户DTO失败: " + e.getMessage());
        }
    }

    /**
     * 将User对象转换为UserDTO对象
     * @param user 用户对象
     * @return 用户DTO对象
     */
    private UserDTO convertToUserDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getUserId());
        dto.setName(user.getNickname() != null ? user.getNickname() :
                user.getRealName() != null ? user.getRealName() : "用户" + user.getUserId());
        dto.setPhone(user.getPhoneNumber());
        dto.setEmail(user.getEmail());
        dto.setLevel(user.getMembershipLevel());
        if (user.getCreatedTime() != null) {
            dto.setCreateTime(user.getCreatedTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setCurrentPoints(user.getCurrentPoints() != null ? user.getCurrentPoints() : BigDecimal.ZERO);
        return dto;
    }

    @Override
    public List<User> getUsersByMembershipLevel(String membershipLevel) {
        try {
            log.info("根据会员等级获取用户, membershipLevel: {}", membershipLevel);
            if (membershipLevel == null || membershipLevel.trim().isEmpty()) {
                throw new IllegalArgumentException("会员等级不能为空");
            }
            
            return userMapper.getUsersByMembershipLevel(membershipLevel);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据会员等级获取用户失败, membershipLevel: {}", membershipLevel, e);
            throw new RuntimeException("获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    public PageResult<UserDTO> getUsersByMembershipLevelByPage(Integer currentPage, Integer pageSize, String membershipLevel) {
        try {
            log.info("根据会员等级分页获取用户列表, currentPage: {}, pageSize: {}, membershipLevel: {}", 
                    currentPage, pageSize, membershipLevel);
            
            // 参数验证
            if (membershipLevel == null || membershipLevel.trim().isEmpty()) {
                throw new IllegalArgumentException("会员等级不能为空");
            }
            
            // 参数验证和默认值处理
            if (currentPage == null || currentPage < 1) {
                currentPage = 1;
            }
            if (pageSize == null || pageSize < 1) {
                pageSize = 10;
            }
            
            // 计算偏移量
            int offset = (currentPage - 1) * pageSize;
            
            // 查询总数
            Long total = userMapper.countUsersByMembershipLevel(membershipLevel);
            
            // 分页查询用户列表
            List<User> users = userMapper.getUsersByMembershipLevelByPage(membershipLevel, offset, pageSize);
            
            // 转换为DTO
            List<UserDTO> userDTOs = users.stream().map(this::convertToUserDTO).collect(Collectors.toList());
            
            // 返回分页结果
            return new PageResult<>(userDTOs, total, currentPage, pageSize);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据会员等级分页获取用户列表失败, currentPage: {}, pageSize: {}, membershipLevel: {}", 
                    currentPage, pageSize, membershipLevel, e);
            throw new RuntimeException("根据会员等级分页获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    public List<User> getUsersByAccountStatus(String accountStatus) {
        try {
            log.info("根据账户状态获取用户, accountStatus: {}", accountStatus);
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return userMapper.getUsersByAccountStatus(accountStatus);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据账户状态获取用户失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addUser(User user) {
        try {
            log.info("添加新用户, phoneNumber: {}", user.getPhoneNumber());
            
            // 参数验证
            validateUser(user);
            
            // 验证手机号是否已存在
            User existingUser = userMapper.getUserByPhoneNumber(user.getPhoneNumber());
            if (existingUser != null) {
                throw new RuntimeException("手机号已存在: " + user.getPhoneNumber());
            }
            
            // 设置默认值
            if (user.getCurrentPoints() == null) {
                user.setCurrentPoints(BigDecimal.ZERO);
            }
            if (user.getTotalChargingKwh() == null) {
                user.setTotalChargingKwh(BigDecimal.ZERO);
            }
            if (user.getTotalSwapCount() == null) {
                user.setTotalSwapCount(0);
            }
            if (user.getAccountStatus() == null) {
                user.setAccountStatus("active");
            }
            if (user.getMembershipLevel() == null) {
                user.setMembershipLevel("standard");
            }
            
            // 密码加密
            if (user.getPasswordHash() != null) {
                String encryptedPassword = encryptPassword(user.getPasswordHash());
                user.setPasswordHash(encryptedPassword);
            }
            
            int result = userMapper.addUser(user);
            log.info("用户添加成功, userId: {}", user.getUserId());
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("用户参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("添加用户失败: {}", user, e);
            throw new RuntimeException("添加用户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateUser(User user) {
        try {
            log.info("更新用户信息, userId: {}", user.getUserId());
            
            // 参数验证
            validateUser(user);
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(user.getUserId());
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + user.getUserId());
            }
            
            // 验证手机号是否被其他用户使用
            User phoneUser = userMapper.getUserByPhoneNumber(user.getPhoneNumber());
            if (phoneUser != null && !phoneUser.getUserId().equals(user.getUserId())) {
                throw new RuntimeException("手机号已被其他用户使用: " + user.getPhoneNumber());
            }
            
            // 如果密码有变化，进行加密
            if (user.getPasswordHash() != null && !user.getPasswordHash().equals(existing.getPasswordHash())) {
                String encryptedPassword = encryptPassword(user.getPasswordHash());
                user.setPasswordHash(encryptedPassword);
            } else {
                // 保持原密码
                user.setPasswordHash(existing.getPasswordHash());
            }
            
            int result = userMapper.updateUser(user);
            log.info("用户更新成功, userId: {}", user.getUserId());
            return result;
        } catch (Exception e) {
            log.error("更新用户失败, userId: {}", user.getUserId(), e);
            throw new RuntimeException("更新用户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int deleteUser(Long userId) {
        try {
            log.info("删除用户, userId: {}", userId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.deleteUser(userId);
            log.info("用户删除成功, userId: {}", userId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("删除用户失败, userId: {}", userId, e);
            throw new RuntimeException("删除用户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateUserStatus(Long userId, String accountStatus) {
        try {
            log.info("更新用户状态, userId: {}, accountStatus: {}", userId, accountStatus);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateUserStatus(userId, accountStatus);
            log.info("用户状态更新成功, userId: {}, accountStatus: {}", userId, accountStatus);
            return result;
        } catch (Exception e) {
            log.error("更新用户状态失败, userId: {}, accountStatus: {}", userId, accountStatus, e);
            throw new RuntimeException("更新用户状态失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateUserPoints(Long userId, BigDecimal points) {
        try {
            log.info("更新用户积分, userId: {}, points: {}", userId, points);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (points == null) {
                throw new IllegalArgumentException("积分不能为空");
            }
            if (points.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("积分不能为负数");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateUserPoints(userId, points);
            log.info("用户积分更新成功, userId: {}, points: {}", userId, points);
            return result;
        } catch (Exception e) {
            log.error("更新用户积分失败, userId: {}, points: {}", userId, points, e);
            throw new RuntimeException("更新用户积分失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateLastLoginTime(Long userId, LocalDateTime loginTime) {
        try {
            log.info("更新用户最后登录时间, userId: {}", userId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            LocalDateTime time = loginTime != null ? loginTime : LocalDateTime.now();
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateLastLoginTime(userId, time);
            log.info("用户最后登录时间更新成功, userId: {}", userId);
            return result;
        } catch (Exception e) {
            log.error("更新用户最后登录时间失败, userId: {}", userId, e);
            throw new RuntimeException("更新最后登录时间失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int incrementSwapCount(Long userId) {
        try {
            log.info("增加用户换电次数, userId: {}", userId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.incrementSwapCount(userId);
            log.info("用户换电次数增加成功, userId: {}", userId);
            return result;
        } catch (Exception e) {
            log.error("增加用户换电次数失败, userId: {}", userId, e);
            throw new RuntimeException("增加换电次数失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int addChargingKwh(Long userId, BigDecimal kwh) {
        try {
            log.info("增加用户充电电量, userId: {}, kwh: {}", userId, kwh);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (kwh == null || kwh.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("充电电量必须大于0");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.addChargingKwh(userId, kwh);
            log.info("用户充电电量增加成功, userId: {}, kwh: {}", userId, kwh);
            return result;
        } catch (Exception e) {
            log.error("增加用户充电电量失败, userId: {}, kwh: {}", userId, kwh, e);
            throw new RuntimeException("增加充电电量失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateMembershipLevel(Long userId, String membershipLevel) {
        try {
            log.info("更新用户会员等级, userId: {}, membershipLevel: {}", userId, membershipLevel);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (membershipLevel == null || membershipLevel.trim().isEmpty()) {
                throw new IllegalArgumentException("会员等级不能为空");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateMembershipLevel(userId, membershipLevel);
            log.info("用户会员等级更新成功, userId: {}, membershipLevel: {}", userId, membershipLevel);
            return result;
        } catch (Exception e) {
            log.error("更新用户会员等级失败, userId: {}, membershipLevel: {}", userId, membershipLevel, e);
            throw new RuntimeException("更新会员等级失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updatePassword(Long userId, String passwordHash) {
        try {
            log.info("更新用户密码, userId: {}", userId);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (passwordHash == null || passwordHash.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 密码加密
            String encryptedPassword = encryptPassword(passwordHash);
            
            int result = userMapper.updatePassword(userId, encryptedPassword);
            log.info("用户密码更新成功, userId: {}", userId);
            return result;
        } catch (Exception e) {
            log.error("更新用户密码失败, userId: {}", userId, e);
            throw new RuntimeException("更新密码失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateNickname(Long userId, String nickname) {
        try {
            log.info("更新用户昵称, userId: {}, nickname: {}", userId, nickname);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (nickname == null || nickname.trim().isEmpty()) {
                throw new IllegalArgumentException("昵称不能为空");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateNickname(userId, nickname.trim());
            log.info("用户昵称更新成功, userId: {}, nickname: {}", userId, nickname);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("更新用户昵称失败, userId: {}, nickname: {}", userId, nickname, e);
            throw new RuntimeException("更新昵称失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updatePhoneNumber(Long userId, String phoneNumber) {
        try {
            log.info("更新用户联系电话, userId: {}, phoneNumber: {}", userId, phoneNumber);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("联系电话不能为空");
            }
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("联系电话格式不正确");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 验证手机号是否被其他用户使用
            User phoneUser = userMapper.getUserByPhoneNumber(phoneNumber);
            if (phoneUser != null && !phoneUser.getUserId().equals(userId)) {
                throw new RuntimeException("联系电话已被其他用户使用: " + phoneNumber);
            }
            
            int result = userMapper.updatePhoneNumber(userId, phoneNumber.trim());
            log.info("用户联系电话更新成功, userId: {}, phoneNumber: {}", userId, phoneNumber);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("更新用户联系电话失败, userId: {}, phoneNumber: {}", userId, phoneNumber, e);
            throw new RuntimeException("更新联系电话失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateEmail(Long userId, String email) {
        try {
            log.info("更新用户邮箱, userId: {}, email: {}", userId, email);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("邮箱不能为空");
            }
            
            // 验证邮箱格式
            if (!isValidEmail(email)) {
                throw new IllegalArgumentException("邮箱格式不正确");
            }
            
            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            int result = userMapper.updateEmail(userId, email.trim());
            log.info("用户邮箱更新成功, userId: {}, email: {}", userId, email);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("更新用户邮箱失败, userId: {}, email: {}", userId, email, e);
            throw new RuntimeException("更新邮箱失败: " + e.getMessage());
        }
    }

    @Override
    public int countUsersByStatus(String accountStatus) {
        try {
            log.info("统计用户数量, accountStatus: {}", accountStatus);
            
            if (accountStatus == null || accountStatus.trim().isEmpty()) {
                throw new IllegalArgumentException("账户状态不能为空");
            }
            
            return userMapper.countUsersByStatus(accountStatus);
        } catch (Exception e) {
            log.error("统计用户数量失败, accountStatus: {}", accountStatus, e);
            throw new RuntimeException("统计用户数量失败: " + e.getMessage());
        }
    }

    @Override
    public List<User> getUsersByRegistrationDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            log.info("根据注册时间范围获取用户, startDate: {}, endDate: {}", startDate, endDate);
            if (startDate == null) {
                throw new IllegalArgumentException("开始时间不能为空");
            }
            if (endDate == null) {
                throw new IllegalArgumentException("结束时间不能为空");
            }
            if (startDate.isAfter(endDate)) {
                throw new IllegalArgumentException("开始时间不能晚于结束时间");
            }
            
            return userMapper.getUsersByRegistrationDateRange(startDate, endDate);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("根据注册时间范围获取用户失败, startDate: {}, endDate: {}", startDate, endDate, e);
            throw new RuntimeException("获取用户列表失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean registerUser(String phoneNumber, String password, String nickname) {
        try {
            log.info("用户注册, phoneNumber: {}, nickname: {}", phoneNumber, nickname);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (password.length() < MIN_PASSWORD_LENGTH) {
                throw new IllegalArgumentException("密码长度不能少于" + MIN_PASSWORD_LENGTH + "位");
            }
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("手机号格式不正确");
            }
            
            // 验证手机号是否已存在
            User existingUser = userMapper.getUserByPhoneNumber(phoneNumber);
            if (existingUser != null) {
                throw new RuntimeException("手机号已存在: " + phoneNumber);
            }
            
            User user = new User();
            user.setPhoneNumber(phoneNumber);
            user.setPasswordHash(password);
            user.setNickname(nickname != null ? nickname : "用户" + phoneNumber.substring(7));
            user.setAccountStatus("active");
            user.setMembershipLevel("normal");
            user.setCurrentPoints(BigDecimal.ZERO);
            user.setTotalChargingKwh(BigDecimal.ZERO);
            user.setTotalSwapCount(0);
            
            int result = addUser(user);
            boolean success = result > 0;
            
            if (success) {
                log.info("用户注册成功, userId: {}", user.getUserId());
            } else {
                log.error("用户注册失败, phoneNumber: {}", phoneNumber);
            }
            
            return success;
        } catch (Exception e) {
            log.error("用户注册失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("用户注册失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean loginUser(String phoneNumber, String password) {
        try {
            log.info("用户登录, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 获取用户信息
            User user = userMapper.getUserByPhoneNumber(phoneNumber);
            if (user == null) {
                throw new RuntimeException("用户不存在: " + phoneNumber);
            }
            
            // 验证账户状态
            if (!"active".equals(user.getAccountStatus())) {
                throw new RuntimeException("账户状态异常: " + user.getAccountStatus());
            }
            
            // 验证密码
            String encryptedPassword = encryptPassword(password);
            if (!encryptedPassword.equals(user.getPasswordHash())) {
                throw new RuntimeException("密码错误");
            }
            
            // 更新最后登录时间
            userMapper.updateLastLoginTime(user.getUserId(), LocalDateTime.now());
            
            log.info("用户登录成功, userId: {}", user.getUserId());
            return true;
        } catch (Exception e) {
            log.error("用户登录失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("用户登录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean addPoints(Long userId, BigDecimal points) {
        try {
            log.info("增加用户积分, userId: {}, points: {}", userId, points);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (points == null || points.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("积分必须大于0");
            }
            
            // 验证用户是否存在
            User user = userMapper.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            BigDecimal newPoints = user.getCurrentPoints().add(points);
            int result = userMapper.updateUserPoints(userId, newPoints);
            boolean success = result > 0;
            
            if (success) {
                log.info("用户积分增加成功, userId: {}, points: {}, total: {}", userId, points, newPoints);
            } else {
                log.error("用户积分增加失败, userId: {}", userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("增加用户积分失败, userId: {}, points: {}", userId, points, e);
            throw new RuntimeException("增加积分失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean deductPoints(Long userId, BigDecimal points) {
        try {
            log.info("扣除用户积分, userId: {}, points: {}", userId, points);
            
            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }
            if (points == null || points.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("积分必须大于0");
            }
            
            // 验证用户是否存在
            User user = userMapper.getUserById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }
            
            // 检查积分是否足够
            if (user.getCurrentPoints().compareTo(points) < 0) {
                throw new RuntimeException("积分不足，当前积分: " + user.getCurrentPoints() + ", 需要积分: " + points);
            }
            
            BigDecimal newPoints = user.getCurrentPoints().subtract(points);
            int result = userMapper.updateUserPoints(userId, newPoints);
            boolean success = result > 0;
            
            if (success) {
                log.info("用户积分扣除成功, userId: {}, points: {}, remaining: {}", userId, points, newPoints);
            } else {
                log.error("用户积分扣除失败, userId: {}", userId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("扣除用户积分失败, userId: {}, points: {}", userId, points, e);
            throw new RuntimeException("扣除积分失败: " + e.getMessage());
        }
    }

    @Override
    public boolean validateUserCredentials(String phoneNumber, String password) {
        try {
            log.info("验证用户凭证, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            
            // 获取用户信息
            User user = userMapper.getUserByPhoneNumber(phoneNumber);
            if (user == null) {
                return false;
            }
            
            // 验证账户状态
            if (!"active".equals(user.getAccountStatus())) {
                return false;
            }
            
            // 验证密码
            String encryptedPassword = encryptPassword(password);
            return encryptedPassword.equals(user.getPasswordHash());
        } catch (Exception e) {
            log.error("验证用户凭证失败, phoneNumber: {}", phoneNumber, e);
            return false;
        }
    }

    /**
     * 验证用户参数
     */
    private void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        if (user.getPhoneNumber() == null || user.getPhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("手机号不能为空");
        }
        if (!isValidPhoneNumber(user.getPhoneNumber())) {
            throw new IllegalArgumentException("手机号格式不正确");
        }
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        return Pattern.matches(PHONE_REGEX, phoneNumber);
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes());
    }

    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return Pattern.matches(emailRegex, email);
    }

    @Override
    @Transactional
    public int updateAvatar(Long userId, String avatarUrl) {
        try {
            log.info("更新用户头像, userId: {}, avatarUrl: {}", userId, avatarUrl);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }

            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }

            int result = userMapper.updateAvatar(userId, avatarUrl);
            log.info("用户头像更新成功, userId: {}", userId);
            return result;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("更新用户头像失败, userId: {}, avatarUrl: {}", userId, avatarUrl, e);
            throw new RuntimeException("更新头像失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean forgotPassword(String phoneNumber, String password) {
        try {
            log.info("忘记密码功能, phoneNumber: {}", phoneNumber);
            
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("手机号不能为空");
            }
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("密码不能为空");
            }
            if (password.length() < MIN_PASSWORD_LENGTH) {
                throw new IllegalArgumentException("密码长度不能少于" + MIN_PASSWORD_LENGTH + "位");
            }
            if (!isValidPhoneNumber(phoneNumber)) {
                throw new IllegalArgumentException("手机号格式不正确");
            }
            
            // 检查用户是否存在
            User user = userMapper.getUserByPhoneNumber(phoneNumber);
            if (user == null) {
                log.warn("用户不存在, phoneNumber: {}", phoneNumber);
                return false;
            }
            
            // 加密新密码
            String encryptedPassword = encryptPassword(password);
            
            // 更新密码
            int result = userMapper.updatePasswordByPhoneNumber(phoneNumber, encryptedPassword);
            
            if (result > 0) {
                log.info("密码重置成功, phoneNumber: {}", phoneNumber);
                return true;
            } else {
                log.error("密码重置失败, phoneNumber: {}", phoneNumber);
                return false;
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("忘记密码功能失败, phoneNumber: {}", phoneNumber, e);
            throw new RuntimeException("密码重置失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public int updateUserProfile(Long userId, String nickname, String email, String avatarUrl) {
        try {
            log.info("批量更新用户信息, userId: {}, nickname: {}, email: {}", userId, nickname, email);

            if (userId == null || userId <= 0) {
                throw new IllegalArgumentException("用户ID不能为空或小于等于0");
            }

            // 验证用户是否存在
            User existing = userMapper.getUserById(userId);
            if (existing == null) {
                throw new RuntimeException("用户不存在，userId: " + userId);
            }

            int updatedFields = 0;

            // 更新昵称（如果不为空）
            if (nickname != null && !nickname.trim().isEmpty()) {
                if (userMapper.updateNickname(userId, nickname.trim()) > 0) {
                    updatedFields++;
                }
            }

            // 更新邮箱（如果不为空）
            if (email != null && !email.trim().isEmpty()) {
                if (!isValidEmail(email)) {
                    throw new IllegalArgumentException("邮箱格式不正确");
                }
                if (userMapper.updateEmail(userId, email.trim()) > 0) {
                    updatedFields++;
                }
            }

            // 更新头像（如果不为空）
            if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
                if (userMapper.updateAvatar(userId, avatarUrl.trim()) > 0) {
                    updatedFields++;
                }
            }

            if (updatedFields == 0) {
                log.warn("没有更新任何字段, userId: {}", userId);
                return 0;
            }

            log.info("用户信息批量更新成功, userId: {}, 更新字段数: {}", userId, updatedFields);
            return updatedFields;
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("批量更新用户信息失败, userId: {}, nickname: {}, email: {}", userId, nickname, email, e);
            throw new RuntimeException("批量更新用户信息失败: " + e.getMessage());
        }
    }
}