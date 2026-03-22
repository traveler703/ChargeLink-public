package com.chargelink.chargelink.Util;

import java.math.BigDecimal;

/**
 * 地理位置工具类
 * 提供距离计算和坐标解析功能
 */
public class GeoUtils {

    // 地球平均半径（公里）
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 使用 Haversine 公式计算两点之间的距离（公里）
     * 
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 两点之间的距离（公里）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将角度转换为弧度
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        // Haversine 公式
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1Rad) * Math.cos(lat2Rad)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * 使用 BigDecimal 参数计算距离
     */
    public static double calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return Double.MAX_VALUE; // 无法计算时返回最大值
        }
        return calculateDistance(
            lat1.doubleValue(), lon1.doubleValue(),
            lat2.doubleValue(), lon2.doubleValue()
        );
    }

    /**
     * 解析 GPS 坐标字符串（格式：经度,纬度）
     * 
     * @param gpsCoordinates GPS 坐标字符串，如 "116.4074,39.9042"
     * @return double[] 数组 [纬度, 经度]，解析失败返回 null
     */
    public static double[] parseGpsCoordinates(String gpsCoordinates) {
        if (gpsCoordinates == null || gpsCoordinates.trim().isEmpty()) {
            return null;
        }
        
        try {
            String[] parts = gpsCoordinates.split(",");
            if (parts.length != 2) {
                return null;
            }
            double longitude = Double.parseDouble(parts[0].trim());
            double latitude = Double.parseDouble(parts[1].trim());
            return new double[]{latitude, longitude};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
