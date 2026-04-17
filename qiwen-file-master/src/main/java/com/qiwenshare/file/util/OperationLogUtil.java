package com.qiwenshare.file.util;

import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.file.domain.OperationLogBean;

import javax.servlet.http.HttpServletRequest;

public class OperationLogUtil {

    public static OperationLogBean getOperationLogObj(HttpServletRequest request, String userId, String status,
                                                       String module, String operation, String detail) {
        OperationLogBean log = new OperationLogBean();
        log.setUserId(userId);
        log.setCreateTime(DateUtil.getCurrentTime());
        log.setIpAddress(getClientIpAddress(request));
        log.setModule(module);
        log.setOperation(operation);
        log.setDetails(detail);
        log.setStatus(status);
        log.setOperationType(inferOperationType(request.getMethod()));
        log.setRequestUri(request.getRequestURI());
        log.setRequestMethod(request.getMethod());
        log.setUserAgent(request.getHeader("User-Agent"));
        return log;
    }

    public static OperationLogBean getOperationLogObj(HttpServletRequest request, JwtUser user, String status,
                                                       String module, String operation, String detail) {
        OperationLogBean log = getOperationLogObj(request, user != null ? user.getUserId() : null, status, module, operation, detail);
        if (user != null) {
            log.setUsername(user.getUsername());
        }
        return log;
    }

    private static String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private static String inferOperationType(String httpMethod) {
        if (httpMethod == null) return "QUERY";
        switch (httpMethod.toUpperCase()) {
            case "POST": return "CREATE";
            case "PUT": return "UPDATE";
            case "DELETE": return "DELETE";
            case "GET": return "QUERY";
            default: return "OTHER";
        }
    }
}
