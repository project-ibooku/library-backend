package org.duckdns.ibooku.util;

public class IpUtils {
    /** IPv6는 한 사용자가 주소를 바꿔가며 한도를 피할 수 있으므로 앞 64비트(/64)로 묶는다. */
    public static String limitKey(String address) {
        if (!address.contains(":")) {
            return address;
        }
        // 서블릿 컨테이너는 IPv6 주소를 줄이지 않은 8묶음 형식으로 준다. 줄인 형식이면 전체 주소를 쓴다.
        String[] groups = address.split(":");
        return groups.length == 8 && !address.contains("::")
                ? String.join(":", groups[0], groups[1], groups[2], groups[3])
                : address;
    }
}
