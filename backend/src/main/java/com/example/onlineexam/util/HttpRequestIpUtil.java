package com.example.onlineexam.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 从 HttpServletRequest 解析客户端 IP（与反向代理头兼容）
 */
public final class HttpRequestIpUtil {

    private HttpRequestIpUtil() {
    }

    public static String getClientIpAddress(HttpServletRequest request) {
        String ip = null;
        String[] headerNames = {
                "X-Forwarded-For",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_CLIENT_IP",
                "HTTP_X_FORWARDED_FOR"
        };

        for (String headerName : headerNames) {
            ip = request.getHeader(headerName);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                if (ip.contains(",")) {
                    return "用户IP异常";
                }
                break;
            }
        }

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        return ip != null ? ip : "unknown";
    }
}
