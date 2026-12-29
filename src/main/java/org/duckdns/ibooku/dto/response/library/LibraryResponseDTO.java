package org.duckdns.ibooku.dto.response.library;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "주변 도서관과 대출 가능 여부")
@Builder
public record LibraryResponseDTO(
        @Schema(description = "도서관 번호", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        int id,

        @Schema(description = "도서관 이름", example = "가짜 도서관", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "도서관 정보나루의 도서관 코드", example = "DEMO01", requiredMode = Schema.RequiredMode.REQUIRED)
        String libCode,

        @Schema(description = "주소", example = "서울특별시 데모구 가짜로 1", requiredMode = Schema.RequiredMode.REQUIRED)
        String address,

        @Schema(description = "운영 시간 안내", example = "평일 09:00~18:00", requiredMode = Schema.RequiredMode.REQUIRED)
        String content,

        @Schema(description = "전화번호", example = "02-000-0001", requiredMode = Schema.RequiredMode.REQUIRED)
        String telephone,

        @Schema(description = "누리집 주소", example = "https://example.com/library/1", requiredMode = Schema.RequiredMode.REQUIRED)
        String website,

        @Schema(description = "위도", example = "37.58", requiredMode = Schema.RequiredMode.REQUIRED)
        Double lat,

        @Schema(description = "경도", example = "126.99", requiredMode = Schema.RequiredMode.REQUIRED)
        Double lon,

        @Schema(description = "지금 대출할 수 있으면 true. 소장하지 않거나, 대출 중이거나, 정보나루에서 확인할 수 없으면 false", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean bookExist,

        @Schema(description = "요청한 위치에서의 직선거리(m)", example = "1836.17", requiredMode = Schema.RequiredMode.REQUIRED)
        Double distance
) {
}
