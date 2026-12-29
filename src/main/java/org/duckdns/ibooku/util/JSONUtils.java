package org.duckdns.ibooku.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class JSONUtils {
    public static JsonObject parse(String json) {
        try {
            JsonParser jsonParser = new JsonParser();
            return (JsonObject) jsonParser.parse(json);
        } catch(Exception e) {
            throw new RuntimeException("JSON 파싱 오류발생", e);
        }
    }

    /** 값이 없거나 null이면 빈 문자열을 돌려준다. */
    public static String getString(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }
}
