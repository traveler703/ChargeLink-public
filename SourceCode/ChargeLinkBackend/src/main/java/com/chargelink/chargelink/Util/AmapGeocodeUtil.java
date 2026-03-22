package com.chargelink.chargelink.Util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * 高德地图地理编码工具类
 * 功能：将地址文本转换为经纬度坐标
 */
@Slf4j
@Component
public class AmapGeocodeUtil {

    // 高德地图地理编码API地址
    private static final String GEOCODE_API_URL = "https://restapi.amap.com/v3/geocode/geo";

    @Value("${amap.key:}")
    private String apiKey;

    /**
     * 地理编码结果数据类
     */
    public static class GeocodeResult {
        private String status;
        private String info;
        private String formattedAddress;
        private String country;
        private String province;
        private String city;
        private String district;
        private String street;
        private String number;
        private String level;
        private String location;
        private String longitude;
        private String latitude;

        public boolean isSuccess() {
            return "1".equals(status);
        }

        // Getters and Setters
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getInfo() { return info; }
        public void setInfo(String info) { this.info = info; }
        public String getFormattedAddress() { return formattedAddress; }
        public void setFormattedAddress(String formattedAddress) { this.formattedAddress = formattedAddress; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getDistrict() { return district; }
        public void setDistrict(String district) { this.district = district; }
        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }
        public String getNumber() { return number; }
        public void setNumber(String number) { this.number = number; }
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public String getLongitude() { return longitude; }
        public void setLongitude(String longitude) { this.longitude = longitude; }
        public String getLatitude() { return latitude; }
        public void setLatitude(String latitude) { this.latitude = latitude; }
    }

    /**
     * 调用高德地图地理编码API
     * @param address 地址文本
     * @return 地理编码结果
     */
    public GeocodeResult geocodeAddress(String address) throws IOException, InterruptedException {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new RuntimeException("高德地图API密钥未配置，请在application.yml中配置amap.key");
        }

        // URL编码地址参数
        String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
        
        // 构建请求URL
        String url = String.format("%s?address=%s&key=%s", GEOCODE_API_URL, encodedAddress, apiKey);
        
        log.info("调用高德地图API，地址: {}", address);
        
        // 创建HTTP客户端
        HttpClient client = HttpClient.newHttpClient();
        
        // 创建HTTP请求
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // 发送请求并获取响应
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        
        String responseBody = response.body();
        log.debug("高德地图API响应: {}", responseBody);
        
        // 解析JSON响应
        return parseResponse(responseBody);
    }

    /**
     * 解析API响应JSON
     * @param jsonResponse JSON响应字符串
     * @return 地理编码结果
     */
    private GeocodeResult parseResponse(String jsonResponse) {
        try {
            JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
            
            String status = jsonObject.get("status").getAsString();
            String info = jsonObject.get("info").getAsString();
            String infocode = getStringValue(jsonObject, "infocode");
            
            GeocodeResult result = new GeocodeResult();
            result.setStatus(status);
            result.setInfo(info);
            
            if ("1".equals(status)) {
                // 查询成功
                if (jsonObject.has("geocodes")) {
                    JsonArray geocodes = jsonObject.getAsJsonArray("geocodes");
                    if (geocodes != null && geocodes.size() > 0) {
                        JsonObject geocode = geocodes.get(0).getAsJsonObject();
                        
                        result.setFormattedAddress(getStringValue(geocode, "formatted_address"));
                        result.setCountry(getStringValue(geocode, "country"));
                        result.setProvince(getStringValue(geocode, "province"));
                        result.setCity(getStringValue(geocode, "city"));
                        result.setDistrict(getStringValue(geocode, "district"));
                        result.setStreet(getStringValue(geocode, "street"));
                        result.setNumber(getStringValue(geocode, "number"));
                        result.setLevel(getStringValue(geocode, "level"));
                        
                        String location = getStringValue(geocode, "location");
                        result.setLocation(location);
                        
                        // 解析经纬度
                        if (location != null && !location.isEmpty()) {
                            String[] coords = location.split(",");
                            if (coords.length == 2) {
                                result.setLongitude(coords[0]);
                                result.setLatitude(coords[1]);
                            }
                        }
                    } else {
                        // geocodes数组为空
                        result.setInfo("未找到匹配的地址结果");
                    }
                } else {
                    // 没有geocodes字段
                    result.setInfo("API响应中未包含地址信息");
                }
            } else {
                // 查询失败，使用API返回的错误信息
                result.setInfo(info + (infocode != null && !infocode.isEmpty() ? " (错误码: " + infocode + ")" : ""));
            }
            
            return result;
        } catch (Exception e) {
            log.error("解析高德地图API响应失败: {}", e.getMessage());
            log.error("响应内容: {}", jsonResponse);
            
            // 返回一个失败的结果对象
            GeocodeResult result = new GeocodeResult();
            result.setStatus("0");
            result.setInfo("解析响应时发生错误: " + e.getMessage());
            return result;
        }
    }

    /**
     * 安全获取JSON字符串值
     * 处理字符串、数组、null等情况
     */
    private String getStringValue(JsonObject json, String key) {
        if (!json.has(key)) {
            return "";
        }
        
        try {
            var element = json.get(key);
            if (element.isJsonNull()) {
                return "";
            }
            
            // 如果是数组，返回空字符串（空数组表示没有值）
            if (element.isJsonArray()) {
                JsonArray array = element.getAsJsonArray();
                // 如果数组不为空，尝试获取第一个元素
                if (array.size() > 0) {
                    var firstElement = array.get(0);
                    if (firstElement.isJsonPrimitive() && firstElement.getAsJsonPrimitive().isString()) {
                        return firstElement.getAsString();
                    }
                }
                return "";
            }
            
            // 如果是字符串，直接返回
            if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
                return element.getAsString();
            }
            
            return "";
        } catch (Exception e) {
            // 如果解析失败，返回空字符串
            return "";
        }
    }
}

