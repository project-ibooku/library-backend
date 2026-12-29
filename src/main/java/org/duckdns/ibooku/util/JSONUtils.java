package org.duckdns.ibooku.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JSONUtils {
    public static JsonObject parse(String json) {
        try {
            return JsonParser.parseString(json).getAsJsonObject();
        } catch(Exception e) {
            throw new RuntimeException("JSON 파싱 오류발생", e);
        }
    }

    /** 값이 없거나 null이면 빈 문자열을 돌려준다. */
    public static String getString(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    /** 외부 API가 요청 값을 응답에 되돌려 주더라도 인증키가 앱에 전달되지 않게 지운다. */
    public static JsonObject removeKey(JsonObject object, String key) {
        String json = object.toString();
        return json.contains(key) ? parse(json.replace(key, "")) : object;
    }
}
