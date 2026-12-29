package org.duckdns.ibooku.util;

public class StringUtils {
    /** 로그나 응답에 이메일 전체가 드러나지 않도록 앞 두 글자만 남긴다. 예: ab***@example.com */
    public static String maskEmail(String email) {
        if (email == null) {
            return null;
        }
        int at = email.lastIndexOf('@');
        if (at < 0) {
            return "***";
        }
        return email.substring(0, Math.min(2, at / 2)) + "***" + email.substring(at);
    }
}
