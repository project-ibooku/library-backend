package org.duckdns.ibooku.dto.request.external;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** X는 경도, Y는 위도다. TMAP이 지원하는 국내 좌표만 받는다. */
@Schema(description = "도보 경로 요청. X는 경도, Y는 위도(WGS84)이고 국내 좌표만 받는다.")
public record PedestrianRouteRequestDTO(
        @Schema(description = "출발지 경도", example = "126.978")
        @NotNull @DecimalMin("124") @DecimalMax("132") Double startX,

        @Schema(description = "출발지 위도", example = "37.5665")
        @NotNull @DecimalMin("33") @DecimalMax("39") Double startY,

        @Schema(description = "도착지 경도", example = "126.99")
        @NotNull @DecimalMin("124") @DecimalMax("132") Double endX,

        @Schema(description = "도착지 위도", example = "37.58")
        @NotNull @DecimalMin("33") @DecimalMax("39") Double endY,

        @Schema(description = "출발지 이름. 제어 문자는 쓸 수 없다.", example = "출발")
        @NotBlank @Size(min = 1, max = 100) @Pattern(regexp = "^[^\\x00-\\x1F\\x7F]*$", message = "제어 문자는 쓸 수 없습니다") String startName,

        @Schema(description = "도착지 이름. 제어 문자는 쓸 수 없다.", example = "도착")
        @NotBlank @Size(min = 1, max = 100) @Pattern(regexp = "^[^\\x00-\\x1F\\x7F]*$", message = "제어 문자는 쓸 수 없습니다") String endName
) {
    /** 위치를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "PedestrianRouteRequestDTO[]";
    }
}
