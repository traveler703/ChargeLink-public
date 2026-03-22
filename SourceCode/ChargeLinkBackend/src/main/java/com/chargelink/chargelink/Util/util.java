package com.chargelink.chargelink.Util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间工具类
 */
public class util {

    /**
     * 格式化LocalDateTime为字符串
     * @param localDateTime 时间对象
     * @return 格式化后的时间字符串，如果时间为空返回空字符串
     */
    public static String format(LocalDateTime localDateTime) {
        if (localDateTime == null) return "";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return localDateTime.format(formatter);
    }
}