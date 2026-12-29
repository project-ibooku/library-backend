package org.duckdns.ibooku.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtils {
    public static boolean fullMatch(String pattern, String key) {
        if (isNullOrEmpty(key)) {
            return false;
        }

        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(key);

        while(m.matches()) {
            return true;
        }

        return false;
    }

    private static String parseString(String url, String[] patterns) {
        for (String pattern : patterns) {
            List<String> keys = parseGroup(pattern, url);
            if (keys != null && !keys.isEmpty()) {
                return keys.get(0);
            }
        }

        return null;
    }

    public static List<String> parseGroup(String pattern, String key) {
        if (isNullOrEmpty(key)) {
            return null;
        }

        Pattern p = Pattern.compile(pattern);
        Matcher matcher = p.matcher(key);

        List<String> list = new ArrayList<>();
        while (matcher.find()) {
            int cnt = matcher.groupCount();

            for (int i = 1; i <= cnt; i++) {
                list.add(matcher.group(i));
            }
        }

        return list;
    }

    public static boolean isNullOrEmpty(String s) {
        if (s == null) {
            return true;
        }

        return s.isEmpty();
    }

    public static boolean isNotNullOrEmpty(String s) {
        if (s == null) {
            return false;
        }
        if (s.equals("")) {
            return false;
        }

        return !s.isEmpty();
    }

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
