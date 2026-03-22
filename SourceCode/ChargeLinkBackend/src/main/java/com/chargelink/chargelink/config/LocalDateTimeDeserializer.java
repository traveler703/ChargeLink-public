package com.chargelink.chargelink.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
    
    private static final DateTimeFormatter SIMPLE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter SIMPLE_FORMATTER_WITH_MILLIS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
    
    @Override
    public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String dateString = p.getText();
        if (dateString == null || dateString.trim().isEmpty()) {
            return null;
        }
        
        // 移除时区信息（Z或+08:00等），只保留日期时间部分
        dateString = dateString.replaceAll("Z$", "").replaceAll("[+-]\\d{2}:\\d{2}$", "");
        
        // 尝试多种格式解析
        try {
            // 如果包含毫秒
            if (dateString.contains(".")) {
                // 提取毫秒部分
                String[] parts = dateString.split("\\.");
                if (parts.length >= 2) {
                    String mainPart = parts[0];
                    String millisPart = parts[1].replaceAll("[^0-9]", "");
                    // 确保毫秒部分是3位（截取或补0）
                    if (millisPart.length() > 3) {
                        millisPart = millisPart.substring(0, 3);
                    } else {
                        // 右补0到3位
                        while (millisPart.length() < 3) {
                            millisPart += "0";
                        }
                    }
                    dateString = mainPart + "." + millisPart;
                    return LocalDateTime.parse(dateString, SIMPLE_FORMATTER_WITH_MILLIS);
                }
            }
            // 尝试简单格式（不含毫秒）
            return LocalDateTime.parse(dateString, SIMPLE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IOException("无法解析日期时间: " + p.getText() + " (处理后: " + dateString + ")", e);
        }
    }
}

