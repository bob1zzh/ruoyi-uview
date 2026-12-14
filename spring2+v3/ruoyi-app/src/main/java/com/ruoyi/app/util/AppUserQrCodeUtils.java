package com.ruoyi.app.util;

public class AppUserQrCodeUtils {
    public static String generateDistributionQrCode(String baseUrl, Long userId) {
        return baseUrl + "/?in_code=" + userId;
    }

    public static String buildDistributionUrl(String baseUrl, Long userId) {
        return baseUrl + "/?in_code=" + userId;
    }
}
