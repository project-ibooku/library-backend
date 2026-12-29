package org.duckdns.ibooku.dto.request.external;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** X는 경도, Y는 위도다. TMAP이 지원하는 국내 좌표만 받는다. */
public record PedestrianRouteRequestDTO(
        @Schema(example = "126.9780") @NotNull @DecimalMin("124") @DecimalMax("132") Double startX,
        @Schema(example = "37.5665") @NotNull @DecimalMin("33") @DecimalMax("39") Double startY,
        @Schema(example = "126.9900") @NotNull @DecimalMin("124") @DecimalMax("132") Double endX,
        @Schema(example = "37.5800") @NotNull @DecimalMin("33") @DecimalMax("39") Double endY,
        @Schema(example = "출발") @NotBlank @Size(max = 100) @Pattern(regexp = "\\P{Cntrl}*") String startName,
        @Schema(example = "도착") @NotBlank @Size(max = 100) @Pattern(regexp = "\\P{Cntrl}*") String endName
) {
    /** 위치를 로그에 남기지 않는다. */
    @Override
    public String toString() {
        return "PedestrianRouteRequestDTO[]";
    }
}
