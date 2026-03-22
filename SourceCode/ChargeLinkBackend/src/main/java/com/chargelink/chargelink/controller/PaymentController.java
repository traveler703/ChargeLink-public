package com.chargelink.chargelink.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.domain.Payment;
import com.chargelink.chargelink.service.PaymentService;
import com.chargelink.chargelink.service.AlipayService;
import com.chargelink.chargelink.mapper.PaymentMapper;
import com.chargelink.chargelink.mapper.SubscriptionMapper;
import com.chargelink.chargelink.domain.Subscription;
import com.chargelink.chargelink.DTO.OrderListItemDTO;
import com.chargelink.chargelink.DTO.OrderListSummaryDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.alipay.api.AlipayApiException;

@Slf4j
@Tag(name = "payment", description = "支付和订单管理接口")
@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private AlipayService alipayService;

    @Autowired
    private SubscriptionMapper subscriptionMapper;

    @Autowired
    private com.chargelink.chargelink.mapper.RechargeOrderMapper rechargeOrderMapper;

    @Operation(
        summary = "获取用户订单列表（完整数据）", 
        description = "获取用户的订单列表，包含完整数据（包括计费策略详情等）。\n\n" +
                     "注意：此接口返回完整数据，数据量较大。建议使用 /api/orders/summary 接口获取轻量级列表数据。\n\n" +
                     "参数说明：\n" +
                     "- userId: 用户ID（必需）\n" +
                     "- orderStatus: 订单状态筛选，可选值：charging(进行中)、pending_payment(等待支付)、completed(已完成)，不传或传空表示全部\n" +
                     "- serviceType: 服务类型筛选，可选值：swap(换电)、recharge(充电)，不传或传空表示全部"
    )
    @GetMapping("/orders")
    public CommonResult<List<OrderListItemDTO>> getUserOrderList(
            @RequestParam Long userId,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) String serviceType) {
        try {
            if (userId == null || userId <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "用户ID不能为空或小于等于0");
            }

            List<OrderListItemDTO> orderList = paymentService.getUserOrderList(userId, orderStatus, serviceType);
            return CommonResult.success(orderList);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户订单列表失败, userId: {}, orderStatus: {}, serviceType: {}", 
                    userId, orderStatus, serviceType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "获取用户订单列表摘要（轻量级）", 
        description = "获取用户的订单列表摘要，只包含列表页展示所需的基本信息，不包含计费策略详情等重数据。\n\n" +
                     "此接口专为提升列表加载性能而设计，减少数据传输量。\n\n" +
                     "参数说明：\n" +
                     "- userId: 用户ID（必需）\n" +
                     "- orderStatus: 订单状态筛选，可选值：charging(进行中)、pending_payment(等待支付)、completed(已完成)，不传或传空表示全部\n" +
                     "- serviceType: 服务类型筛选，可选值：swap(换电)、recharge(充电)，不传或传空表示全部\n\n" +
                     "返回字段：\n" +
                     "- orderId: 订单ID\n" +
                     "- serviceType: 服务类型（swap/recharge）\n" +
                     "- serviceTypeName: 服务类型显示名称\n" +
                     "- orderStatus: 订单状态\n" +
                     "- orderStatusName: 订单状态显示名称\n" +
                     "- locationName: 位置名称\n" +
                     "- locationAddress: 位置地址\n" +
                     "- startTime: 开始时间\n" +
                     "- endTime: 结束时间\n" +
                     "- amount: 金额\n" +
                     "- paid: 是否已支付"
    )
    @GetMapping("/orders/summary")
    public CommonResult<List<OrderListSummaryDTO>> getUserOrderListSummary(
            @RequestParam Long userId,
            @RequestParam(required = false) String orderStatus,
            @RequestParam(required = false) String serviceType) {
        try {
            if (userId == null || userId <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "用户ID不能为空或小于等于0");
            }

            List<OrderListSummaryDTO> orderList = paymentService.getUserOrderListSummary(userId, orderStatus, serviceType);
            return CommonResult.success(orderList);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取用户订单列表摘要失败, userId: {}, orderStatus: {}, serviceType: {}", 
                    userId, orderStatus, serviceType, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "获取订单详情", 
        description = "根据订单ID获取订单的完整详情信息，包括计费策略详情等。\n\n" +
                     "参数说明：\n" +
                     "- orderId: 订单ID（格式化的订单ID，如 C2025112400000028 或 S2025112400000029）\n\n" +
                     "返回说明：\n" +
                     "返回完整的订单信息，包括所有字段（与 /api/orders 接口返回的单个订单项格式相同）"
    )
    @GetMapping("/orders/{orderId}")
    public CommonResult<OrderListItemDTO> getOrderDetail(@PathVariable String orderId) {
        try {
            if (orderId == null || orderId.isEmpty()) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "订单ID不能为空");
            }

            OrderListItemDTO orderDetail = paymentService.getOrderDetail(orderId);
            return CommonResult.success(orderDetail);
        } catch (IllegalArgumentException e) {
            log.warn("参数验证失败: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (RuntimeException e) {
            log.warn("业务逻辑错误: {}", e.getMessage());
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            log.error("获取订单详情失败, orderId: {}", orderId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(
        summary = "获取用户支付记录（调试用）", 
        description = "直接返回用户的支付记录，用于调试查询是否正确。"
    )
    @GetMapping("/payments/debug")
    public CommonResult<List<Payment>> getPaymentsDebug(@RequestParam Long userId) {
        try {
            if (userId == null || userId <= 0) {
                return CommonResult.error(HttpStatus.BAD_REQUEST.value(), "用户ID不能为空或小于等于0");
            }

            // 直接调用 mapper 查询支付记录
            List<Payment> payments = paymentMapper.getPaymentsByUserId(userId);
            log.info("调试接口查询到支付记录数量: {}, userId: {}", payments != null ? payments.size() : 0, userId);
            return CommonResult.success(payments);
        } catch (Exception e) {
            log.error("获取支付记录失败, userId: {}", userId, e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
        }
    }

    @Operation(summary = "支付宝异步通知回调", description = "接收支付宝支付结果异步通知")
    @PostMapping("/payment/alipay/notify")
    public String alipayNotify(@RequestParam Map<String, String> params, 
                                jakarta.servlet.http.HttpServletRequest request) {
        try {
            // 记录请求信息用于调试
            log.info("========== 收到支付宝异步通知 ==========");
            log.info("请求方法: {}", request.getMethod());
            log.info("请求URL: {}", request.getRequestURL());
            log.info("Content-Type: {}", request.getContentType());
            
            // 尝试从RequestParam获取参数
            if (params != null && !params.isEmpty()) {
                log.info("从@RequestParam获取的参数: {}", params);
            } else {
                log.warn("⚠️ @RequestParam参数为空，尝试从request获取");
                // 如果RequestParam为空，尝试从request中获取
                Map<String, String> requestParams = new HashMap<>();
                request.getParameterMap().forEach((key, values) -> {
                    if (values != null && values.length > 0) {
                        requestParams.put(key, values[0]);
                    }
                });
                params = requestParams;
                log.info("从request获取的参数: {}", params);
            }
            
            if (params == null || params.isEmpty()) {
                log.error("❌ 无法获取回调参数，返回failure");
                return "failure";
            }
            
            log.info("最终使用的回调参数: {}", params);

            // 验证签名
            boolean signVerified = alipayService.verifyNotify(params);
            if (!signVerified) {
                log.warn("支付宝异步通知签名验证失败");
                return "failure";
            }

            // 获取交易信息
            String tradeStatus = params.get("trade_status");
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String totalAmount = params.get("total_amount");

            log.info("支付宝支付通知 - outTradeNo: {}, tradeNo: {}, tradeStatus: {}, totalAmount: {}", 
                    outTradeNo, tradeNo, tradeStatus, totalAmount);

            // 检查支付是否成功
            if (alipayService.isPaymentSuccess(tradeStatus)) {
                log.info("检测到支付成功，开始处理订单状态更新...");
                
                // 根据订单号前缀判断订单类型
                if (outTradeNo != null && outTradeNo.startsWith("RECHARGE_")) {
                    // 处理充电订单支付
                    return handleRechargeOrderPayment(outTradeNo, tradeNo, totalAmount);
                } else if (outTradeNo != null && (outTradeNo.startsWith("CHARGE_PLAN_") || outTradeNo.startsWith("BATTERY_PLAN_"))) {
                    // 处理套餐订阅支付
                    return handleSubscriptionPayment(outTradeNo, tradeNo, totalAmount);
                } else {
                    log.error("无法识别的订单号格式: {}", outTradeNo);
                    log.error("支持的格式: RECHARGE_{orderId}_{timestamp}, CHARGE_PLAN_{subscriptionId}_{timestamp}, BATTERY_PLAN_{subscriptionId}_{timestamp}");
                    return "failure";
                }
            } else {
                log.warn("支付宝支付未成功, tradeStatus: {}, outTradeNo: {}", tradeStatus, outTradeNo);
            }

            return "success";
        } catch (Exception e) {
            log.error("处理支付宝异步通知异常", e);
            return "failure";
        }
    }

    /**
     * 处理充电订单支付
     * 格式: RECHARGE_{orderId}_{timestamp}
     */
    private String handleRechargeOrderPayment(String outTradeNo, String tradeNo, String totalAmount) {
        try {
            // 从outTradeNo中提取orderId
            // 格式: RECHARGE_123_1234567890
            Long orderId = extractRechargeOrderIdFromOutTradeNo(outTradeNo);
            if (orderId == null) {
                log.error("无法从outTradeNo中提取充电订单ID: {}", outTradeNo);
                return "failure";
            }

            log.info("成功提取充电订单ID: {}, 开始查找订单记录...", orderId);
            
            // 查找订单
            com.chargelink.chargelink.domain.RechargeOrder order = rechargeOrderMapper.getRechargeOrderById(orderId);
            if (order == null) {
                log.error("未找到充电订单记录, orderId: {}", orderId);
                return "failure";
            }

            log.info("找到充电订单记录: orderId={}, 当前状态={}, userId={}", 
                    order.getOrderId(), order.getOrderStatus(), order.getUserId());

            // 检查订单状态，避免重复处理
            if (!"pending_payment".equals(order.getOrderStatus())) {
                log.warn("充电订单状态不是pending_payment，可能已经处理过，跳过处理。orderId: {}, 当前状态: {}", 
                        orderId, order.getOrderStatus());
                return "success";
            }

            // 更新订单状态为completed
            log.info("开始更新充电订单状态为completed, orderId: {}", orderId);
            int updateResult = rechargeOrderMapper.updateOrderStatusToCompleted(orderId);
            if (updateResult > 0) {
                log.info("✅ 充电订单状态已成功更新为completed, orderId: {}, tradeNo: {}, totalAmount: {}", 
                        orderId, tradeNo, totalAmount);
            } else {
                log.error("❌ 更新充电订单状态失败, orderId: {}", orderId);
                return "failure";
            }

            // 更新支付记录的完成信息（支付宝支付）
            try {
                Payment existingPayment = paymentMapper.getPaymentByRelatedIdAndType(orderId, "recharge");
                if (existingPayment != null) {
                    LocalDateTime finishTime = LocalDateTime.now();
                    int finishInfoResult = paymentMapper.updatePaymentFinishInfo(
                            existingPayment.getPaymentId(),
                            finishTime,
                            "支付宝"
                    );
                    if (finishInfoResult > 0) {
                        log.info("✅ 充电支付记录完成信息更新成功（支付宝支付）, paymentId: {}, finishTime: {}, paymentMethod: 支付宝",
                                existingPayment.getPaymentId(), finishTime);
                    } else {
                        log.warn("⚠️ 更新充电支付记录完成信息失败, paymentId: {}", existingPayment.getPaymentId());
                    }
                } else {
                    log.warn("⚠️ 未找到对应的支付记录, orderId: {}", orderId);
                }
            } catch (Exception e) {
                log.error("更新充电支付记录完成信息异常, orderId: {}", orderId, e);
                // 不影响主流程，只记录日志
            }

            log.info("充电订单支付成功处理完成 - orderId: {}, outTradeNo: {}, tradeNo: {}, amount: {}", 
                    orderId, outTradeNo, tradeNo, totalAmount);
            return "success";
        } catch (Exception e) {
            log.error("处理充电订单支付回调异常", e);
            return "failure";
        }
    }

    /**
     * 从充电订单号中提取订单ID
     * 格式: RECHARGE_{orderId}_{timestamp}
     */
    private Long extractRechargeOrderIdFromOutTradeNo(String outTradeNo) {
        try {
            if (outTradeNo == null || !outTradeNo.startsWith("RECHARGE_")) {
                return null;
            }
            
            // 分割字符串: RECHARGE_123_1234567890
            String[] parts = outTradeNo.split("_");
            if (parts.length >= 2) {
                // parts[1] 应该是 orderId
                return Long.parseLong(parts[1]);
            }
            return null;
        } catch (Exception e) {
            log.error("提取充电订单ID失败, outTradeNo: {}", outTradeNo, e);
            return null;
        }
    }

    /**
     * 处理套餐订阅支付
     * 格式: CHARGE_PLAN_{subscriptionId}_{timestamp} 或 BATTERY_PLAN_{subscriptionId}_{timestamp}
     */
    private String handleSubscriptionPayment(String outTradeNo, String tradeNo, String totalAmount) {
        try {
            // 从outTradeNo中提取subscriptionId
            Long subscriptionId = extractSubscriptionIdFromOutTradeNo(outTradeNo);
            if (subscriptionId == null) {
                log.error("无法从outTradeNo中提取subscriptionId: {}", outTradeNo);
                return "failure";
            }

            log.info("成功提取subscriptionId: {}, 开始查找订阅记录...", subscriptionId);
            
            // 直接通过subscriptionId查找订阅
            Subscription subscription = subscriptionMapper.getSubscriptionById(subscriptionId);

            if (subscription == null) {
                log.error("未找到订阅记录, subscriptionId: {}", subscriptionId);
                return "failure";
            }

            log.info("找到订阅记录: subscriptionId={}, 当前状态={}, userId={}", 
                    subscription.getSubscriptionId(), subscription.getStatus(), subscription.getUserId());

            // 检查订阅状态，避免重复处理
            if (!"pending_payment".equals(subscription.getStatus())) {
                log.warn("订阅状态不是pending_payment，可能已经处理过，跳过处理。subscriptionId: {}, 当前状态: {}", 
                        subscriptionId, subscription.getStatus());
                return "success";
            }

            // 更新订阅状态为active
            log.info("开始更新订阅状态为active, subscriptionId: {}", subscriptionId);
            int updateResult = subscriptionMapper.updateSubscriptionStatus(subscriptionId, "active");
            if (updateResult > 0) {
                log.info("✅ 订阅状态已成功更新为active, subscriptionId: {}, tradeNo: {}, totalAmount: {}", 
                        subscriptionId, tradeNo, totalAmount);
            } else {
                log.error("❌ 更新订阅状态失败, subscriptionId: {}", subscriptionId);
                return "failure";
            }

            // 更新支付记录的完成信息（支付宝支付）
            try {
                // 根据订单号前缀确定支付类型
                String paymentType = outTradeNo.startsWith("CHARGE_PLAN_") ? "charge_plan" : "battery_plan";
                Payment existingPayment = paymentMapper.getPaymentByRelatedIdAndType(subscriptionId, paymentType);
                if (existingPayment != null) {
                    LocalDateTime finishTime = LocalDateTime.now();
                    int finishInfoResult = paymentMapper.updatePaymentFinishInfo(
                            existingPayment.getPaymentId(),
                            finishTime,
                            "支付宝"
                    );
                    if (finishInfoResult > 0) {
                        log.info("✅ 套餐支付记录完成信息更新成功（支付宝支付）, paymentId: {}, finishTime: {}, paymentMethod: 支付宝",
                                existingPayment.getPaymentId(), finishTime);
                    } else {
                        log.warn("⚠️ 更新套餐支付记录完成信息失败, paymentId: {}", existingPayment.getPaymentId());
                    }
                } else {
                    log.warn("⚠️ 未找到对应的支付记录, subscriptionId: {}, paymentType: {}", subscriptionId, paymentType);
                }
            } catch (Exception e) {
                log.error("更新套餐支付记录完成信息异常, subscriptionId: {}", subscriptionId, e);
                // 不影响主流程，只记录日志
            }

            log.info("套餐订阅支付成功处理完成 - subscriptionId: {}, outTradeNo: {}, tradeNo: {}, amount: {}", 
                    subscriptionId, outTradeNo, tradeNo, totalAmount);
            return "success";
        } catch (Exception e) {
            log.error("处理套餐订阅支付回调异常", e);
            return "failure";
        }
    }

    /**
     * 从商户订单号中提取订阅ID
     * 格式: CHARGE_PLAN_{subscriptionId}_{timestamp} 或 BATTERY_PLAN_{subscriptionId}_{timestamp}
     */
    private Long extractSubscriptionIdFromOutTradeNo(String outTradeNo) {
        try {
            if (outTradeNo == null || !outTradeNo.contains("_")) {
                return null;
            }
            
            // 分割字符串: CHARGE_PLAN_123_1234567890
            String[] parts = outTradeNo.split("_");
            if (parts.length >= 3) {
                // parts[2] 应该是 subscriptionId
                return Long.parseLong(parts[2]);
            }
            return null;
        } catch (Exception e) {
            log.error("提取subscriptionId失败, outTradeNo: {}", outTradeNo, e);
            return null;
        }
    }
    
    /**
     * 从URL中提取IP地址
     */
    private String extractIPFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        try {
            // 提取 http://或https://后面的IP
            String pattern = "(?:http://|https://)([0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3})";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = p.matcher(url);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception e) {
            log.warn("从URL提取IP失败: {}", url, e);
        }
        return null;
    }

    @Operation(
        summary = "测试回调接口（用于验证回调URL是否可访问）",
        description = "用于测试回调接口是否正常工作，可以手动调用验证"
    )
    @GetMapping("/payment/alipay/notify/test")
    public CommonResult<String> testNotify() {
        log.info("✅ 回调测试接口被调用 - 说明回调URL是可以访问的！");
        return CommonResult.success("回调接口正常，URL可以访问！");
    }
    
    @Operation(
        summary = "检查服务器IP地址信息",
        description = "用于检查服务器是否能获取公网IP，帮助判断回调URL是否可访问"
    )
    @GetMapping("/payment/check-ip")
    public CommonResult<Map<String, String>> checkServerIp() {
        Map<String, String> result = new HashMap<>();
        try {
            // 检查配置文件中的notify-url
            String notifyUrl = "https://008bd8c04c03.ngrok-free.app/api/payment/alipay/notify";
            result.put("configured_notify_url", notifyUrl);
            result.put("configured_ip", "ngrok (内网穿透)");
            
            // 判断配置的IP是否为内网IP
            String configuredIp = "111.187.26.112";
            boolean isPrivate = isPrivateIP(configuredIp);
            result.put("configured_ip_type", isPrivate ? "内网IP（运营商NAT）" : "公网IP");
            result.put("is_private_ip", String.valueOf(isPrivate));
            
            // 检查实际加载的配置
            String actualNotifyUrl = alipayService.getNotifyUrlFromConfig();
            result.put("actual_loaded_notify_url", actualNotifyUrl != null ? actualNotifyUrl : "未加载或配置未生效");
            if (actualNotifyUrl != null) {
                String actualIp = extractIPFromUrl(actualNotifyUrl);
                if (actualIp != null) {
                    boolean actualIsPrivate = isPrivateIP(actualIp);
                    result.put("actual_ip", actualIp);
                    result.put("actual_ip_type", actualIsPrivate ? "内网IP" : "公网IP");
                }
            }
            
            if (isPrivate) {
                result.put("warning", "⚠️ 这是内网IP，支付宝无法访问！需要使用公网IP或域名");
                result.put("suggestion", "请使用以下方法之一：1. 查询服务器公网IP并更新配置 2. 使用内网穿透工具（如ngrok） 3. 使用域名");
            } else {
                result.put("status", "✅ 使用的是公网IP，理论上可以被支付宝访问");
                result.put("reminder", "请确保：1. 防火墙开放8080端口 2. 服务已重启使配置生效 3. 等待支付宝回调（可能有延迟）");
            }
            
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("检查IP信息失败", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 判断IP是否为私有（内网）IP
     */
    private boolean isPrivateIP(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        
        try {
            String[] parts = ip.split("\\.");
            if (parts.length != 4) {
                return false;
            }
            
            int first = Integer.parseInt(parts[0]);
            int second = Integer.parseInt(parts[1]);
            
            // 10.0.0.0/8
            if (first == 10) {
                return true;
            }
            
            // 172.16.0.0/12
            if (first == 172 && second >= 16 && second <= 31) {
                return true;
            }
            
            // 192.168.0.0/16
            if (first == 192 && second == 168) {
                return true;
            }
            
            // 100.64.0.0/10 (运营商NAT)
            if (first == 100 && second >= 64 && second <= 127) {
                return true;
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Operation(
        summary = "生成测试支付订单（0.01元）", 
        description = "用于测试支付功能，直接返回0.01元的测试订单字符串，不创建实际订单记录。\n\n" +
                     "这个接口专门用于测试，可以直接调起支付界面。"
    )
    @GetMapping("/payment/test-order")
    public CommonResult<Map<String, String>> getTestPaymentOrder() {
        try {
            log.info("生成测试支付订单（0.01元）...");
            
            // 生成测试订单号
            String outTradeNo = "TEST_ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // 固定金额：0.01元
            BigDecimal totalAmount = new BigDecimal("0.01");
            String subject = "测试订单";
            String body = "测试支付功能";
            
            log.info("测试订单信息: outTradeNo={}, totalAmount={}, subject={}", outTradeNo, totalAmount, subject);
            
            // 生成支付订单字符串
            String payOrderString = alipayService.createAppPayOrder(
                    outTradeNo,
                    totalAmount,
                    subject,
                    body
            );
            
            log.info("测试支付订单生成成功, outTradeNo: {}", outTradeNo);
            
            // 返回订单字符串
            Map<String, String> result = Map.of(
                    "payOrderString", payOrderString,
                    "outTradeNo", outTradeNo,
                    "amount", "0.01",
                    "message", "测试订单生成成功，可以直接调起支付界面"
            );
            
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("生成测试支付订单异常", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "生成测试订单异常: " + e.getMessage());
        }
    }

    @Operation(
        summary = "生成测试支付URL（H5支付，可在浏览器打开）", 
        description = "用于测试支付功能，返回可以在浏览器中打开的H5支付URL。\n\n" +
                     "适用于：\n" +
                     "1. 沙箱支付宝App无法正常使用时\n" +
                     "2. 需要在浏览器中打开支付页面的场景\n\n" +
                     "返回的URL可以直接在手机浏览器中打开，会跳转到支付宝H5支付页面。"
    )
    @GetMapping("/payment/test-order-url")
    public CommonResult<Map<String, String>> getTestPaymentOrderUrl() {
        try {
            log.info("生成测试支付URL（H5支付）...");
            
            // 生成测试订单号
            String outTradeNo = "TEST_ORDER_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
            
            // 固定金额：0.01元
            BigDecimal totalAmount = new BigDecimal("0.01");
            String subject = "测试订单";
            String body = "测试支付功能";
            
            log.info("测试订单信息: outTradeNo={}, totalAmount={}, subject={}", outTradeNo, totalAmount, subject);
            
            // 生成移动H5支付URL
            String payUrl = alipayService.createWapPayUrl(
                    outTradeNo,
                    totalAmount,
                    subject,
                    body
            );
            
            log.info("测试支付URL生成成功, outTradeNo: {}, payUrl长度: {}", outTradeNo, payUrl != null ? payUrl.length() : 0);
            
            // 返回支付URL
            Map<String, String> result = Map.of(
                    "payUrl", payUrl,
                    "outTradeNo", outTradeNo,
                    "amount", "0.01",
                    "message", "测试支付URL生成成功，可以在浏览器中打开此URL进行支付"
            );
            
            return CommonResult.success(result);
        } catch (Exception e) {
            log.error("生成测试支付URL异常", e);
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "生成测试支付URL异常: " + e.getMessage());
        }
    }
}

