package com.qiwenshare.file.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.api.ISysParamService;
import com.qiwenshare.file.domain.SysParam;
import com.qiwenshare.file.dto.param.QueryGroupParamDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "系统参数管理")
@RestController
@RequestMapping("/api/param")
public class SysParamController {
    @Resource
    ISysParamService sysParamService;

    private static final List<String> LOCAL_IP_LIST = Arrays.asList(
            "127.0.0.1",
            "0:0:0:0:0:0:0:1",
            "::1",
            "localhost"
    );

    @Operation(summary = "查询系统参数组", tags = {"系统参数管理"})
    @RequestMapping(value = "/grouplist", method = RequestMethod.GET)
    @ResponseBody
    public RestResult<Map> groupList(
            @Parameter(description = "查询参数dto", required = false)
                    QueryGroupParamDTO queryGroupParamDTO
    ) {
        List<SysParam> list = sysParamService.list(new QueryWrapper<SysParam>().lambda().eq(SysParam::getGroupName, queryGroupParamDTO.getGroupName()));
        Map<String, Object> result = new HashMap<>();

        for (SysParam sysParam : list) {
            result.put(sysParam.getSysParamKey(), sysParam.getSysParamValue());
        }

        return RestResult.success().data(result);
    }

    @Operation(summary = "获取客户端IP地址", tags = {"系统参数管理"})
    @RequestMapping(value = "/clientip", method = RequestMethod.GET)
    @ResponseBody
    public RestResult<Map<String, String>> getClientIp(HttpServletRequest request) {
        String ip = getClientIpAddress(request);
        
        if (isLocalIp(ip)) {
            ip = getPublicIp();
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("ip", ip);
        return RestResult.success().data(result);
    }

    private boolean isLocalIp(String ip) {
        if (ip == null) return true;
        if (LOCAL_IP_LIST.contains(ip)) return true;
        if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.")) {
            return true;
        }
        return false;
    }

    private String getPublicIp() {
        String[] ipServices = {
            "https://myip.ipip.net/json",
            "https://cip.cc/",
            "https://ip.cn/api/index?ip=&type=0",
            "https://ipapi.co/json/",
            "https://httpbin.org/ip",
            "https://ip.useragentinfo.com/json",
            "https://api.ipify.org?format=json",
            "https://api.ip.sb/jsonip"
        };
        
        for (String service : ipServices) {
            try {
                URL url = new URL(service);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                
                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    String jsonResponse = response.toString();
                    String ip = extractIp(service, jsonResponse);
                    if (ip != null && !ip.isEmpty()) {
                        log.info("Successfully got public IP from {}: {}", service, ip);
                        return ip;
                    }
                }
            } catch (Exception e) {
                log.warn("Failed to get public IP from {}: {}", service, e.getMessage());
            }
        }
        
        return "127.0.0.1";
    }

    private String extractIp(String serviceUrl, String response) {
        try {
            String lowerService = serviceUrl.toLowerCase();
            
            if (lowerService.contains("myip.ipip.net")) {
                return extractNestedIp(response, "data", "ip");
            } else if (lowerService.contains("cip.cc")) {
                return extractIpFromCipCc(response);
            } else if (lowerService.contains("ip.cn")) {
                return extractIpFromIpCn(response);
            } else if (lowerService.contains("httpbin.org")) {
                return extractIpByKey(response, "origin");
            } else {
                return extractIpFromJson(response);
            }
        } catch (Exception e) {
            log.warn("Failed to extract IP from response of {}: {}", serviceUrl, e.getMessage());
            return null;
        }
    }

    private String extractNestedIp(String json, String parentKey, String childKey) {
        try {
            int parentStart = json.indexOf("\"" + parentKey + "\"");
            if (parentStart == -1) return null;
            
            int childStart = json.indexOf("\"" + childKey + "\"", parentStart);
            if (childStart == -1) return null;
            
            int ipStart = childStart + childKey.length() + 3;
            while (ipStart < json.length() && (json.charAt(ipStart) == '"' || json.charAt(ipStart) == ':' || json.charAt(ipStart) == ' ')) {
                ipStart++;
            }
            int ipEnd = ipStart;
            while (ipEnd < json.length() && json.charAt(ipEnd) != '"' && json.charAt(ipEnd) != ',') {
                ipEnd++;
            }
            return json.substring(ipStart, ipEnd).trim();
        } catch (Exception e) {
            log.warn("Failed to extract nested IP: {}", e.getMessage());
            return null;
        }
    }

    private String extractIpFromCipCc(String response) {
        try {
            String[] lines = response.split("\n");
            for (String line : lines) {
                if (line.startsWith("IP") && line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        return parts[1].trim();
                    }
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Failed to extract IP from cip.cc response: {}", e.getMessage());
            return null;
        }
    }

    private String extractIpFromIpCn(String response) {
        try {
            if (response.contains("<code>")) {
                int start = response.indexOf("<code>") + 6;
                int end = response.indexOf("</code>", start);
                if (end > start) {
                    String content = response.substring(start, end);
                    String[] parts = content.split(" ");
                    if (parts.length > 0) {
                        return parts[0].trim();
                    }
                }
            }
            return extractIpFromJson(response);
        } catch (Exception e) {
            log.warn("Failed to extract IP from ip.cn response: {}", e.getMessage());
            return null;
        }
    }

    private String extractIpByKey(String json, String key) {
        try {
            if (json.contains("\"" + key + "\"")) {
                int start = json.indexOf("\"" + key + "\"") + key.length() + 3;
                while (start < json.length() && (json.charAt(start) == '"' || json.charAt(start) == ':' || json.charAt(start) == ' ')) {
                    start++;
                }
                int end = start;
                while (end < json.length() && json.charAt(end) != '"' && json.charAt(end) != ',') {
                    end++;
                }
                return json.substring(start, end).trim();
            }
            return null;
        } catch (Exception e) {
            log.warn("Failed to extract IP by key {}: {}", key, e.getMessage());
            return null;
        }
    }

    private String extractIpFromJson(String json) {
        try {
            if (json.contains("\"ip\"")) {
                int start = json.indexOf("\"ip\"") + 5;
                while (start < json.length() && (json.charAt(start) == '"' || json.charAt(start) == ':' || json.charAt(start) == ' ')) {
                    start++;
                }
                int end = start;
                while (end < json.length() && json.charAt(end) != '"' && json.charAt(end) != ',') {
                    end++;
                }
                return json.substring(start, end).trim();
            }
        } catch (Exception e) {
            log.warn("Failed to parse IP from JSON: {}", json);
        }
        return null;
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "127.0.0.1";
    }

}
