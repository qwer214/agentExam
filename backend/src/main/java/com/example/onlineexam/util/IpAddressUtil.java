package com.example.onlineexam.util;

/**
 * IPv4 单 IP 与 CIDR 匹配（用于机房网段白名单/黑名单）
 */
public final class IpAddressUtil {

    private IpAddressUtil() {
    }

    /**
     * @param rule 单 IPv4，如 192.168.1.100；或 CIDR，如 192.168.1.0/24
     * @param clientIp 客户端 IPv4
     */
    public static boolean matches(String rule, String clientIp) {
        if (rule == null || clientIp == null) {
            return false;
        }
        rule = rule.trim();
        clientIp = clientIp.trim();
        if (rule.isEmpty() || clientIp.isEmpty()) {
            return false;
        }
        if (rule.contains("/")) {
            return isIpv4InCidr(clientIp, rule);
        }
        return rule.equals(clientIp);
    }

    private static boolean isIpv4InCidr(String ip, String cidr) {
        try {
            String[] segs = cidr.split("/");
            if (segs.length != 2) {
                return false;
            }
            int prefix = Integer.parseInt(segs[1].trim());
            if (prefix < 0 || prefix > 32) {
                return false;
            }
            long ipLong = ipv4ToLong(ip);
            long netLong = ipv4ToLong(segs[0].trim());
            long mask = prefix == 0 ? 0L : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
            return (ipLong & mask) == (netLong & mask);
        } catch (Exception e) {
            return false;
        }
    }

    private static long ipv4ToLong(String ip) {
        String[] p = ip.split("\\.");
        if (p.length != 4) {
            throw new IllegalArgumentException("not ipv4");
        }
        long r = 0;
        for (int i = 0; i < 4; i++) {
            int n = Integer.parseInt(p[i]);
            if (n < 0 || n > 255) {
                throw new IllegalArgumentException("octet");
            }
            r = (r << 8) + n;
        }
        return r & 0xFFFFFFFFL;
    }
}
