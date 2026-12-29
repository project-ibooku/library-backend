package org.duckdns.ibooku.dto.response.book;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

@Schema(description = "도서 정보. 외부 API에 값이 없는 문자열은 빈 문자열이다.")
@Builder
public record BookResponseDTO(
        @Schema(description = "도서 제목", example = "가짜 도서", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "ISBN. 여러 개면 첫 번째 값", example = "9788936434267", requiredMode = Schema.RequiredMode.REQUIRED)
        String isbn,

        @Schema(description = "표지 이미지 주소. 정보나루에 표지가 없으면 국립중앙도서관 값이라 주소가 아닐 수 있다.", example = "https://example.com/cover.jpg", requiredMode = Schema.RequiredMode.REQUIRED)
        String image,

        @Schema(description = "주제 분류 이름(한국십진분류)", example = "문학", requiredMode = Schema.RequiredMode.REQUIRED)
        String subject,

        @Schema(description = "저자", example = "가짜 저자", requiredMode = Schema.RequiredMode.REQUIRED)
        String author,

        @Schema(description = "발행자", example = "가짜 출판사", requiredMode = Schema.RequiredMode.REQUIRED)
        String publisher,

        @Schema(description = "도서 소개", example = "도서 소개 예시", requiredMode = Schema.RequiredMode.REQUIRED)
        String content,

        @Schema(description = "이 서비스에 등록된 리뷰의 평균 평점(소수 첫째 자리까지). 리뷰가 없으면 null", example = "4.2", requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Double point
) {
    public BookResponseDTO {
        image = image != null && image.contains("kolis_on") ? "http://cover.nl.go.kr/" + image : image;
    }
}
