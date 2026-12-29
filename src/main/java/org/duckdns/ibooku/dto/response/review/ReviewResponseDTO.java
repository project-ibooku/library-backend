package org.duckdns.ibooku.dto.response.review;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.jspecify.annotations.Nullable;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@Schema(description = "리뷰")
@Builder
public record ReviewResponseDTO(
        @Schema(description = "리뷰 번호", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        int id,

        @Schema(description = "작성자 이메일. 앞의 최대 두 글자와 도메인만 보이고 나머지는 가린다.", example = "de***@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Schema(description = "작성자 닉네임", example = "데모일", requiredMode = Schema.RequiredMode.REQUIRED)
        String nickname,

        @Schema(description = "도서 제목. 도서를 찾지 못하거나 조회에 실패하면 빈 문자열이다.", example = "가짜 도서", requiredMode = Schema.RequiredMode.REQUIRED)
        String bookName,

        @Schema(description = "도서 저자. 도서를 찾지 못하거나 조회에 실패하면 빈 문자열이다.", example = "가짜 저자", requiredMode = Schema.RequiredMode.REQUIRED)
        String bookAuthor,

        @Schema(description = "도서 ISBN", example = "9788936434267", requiredMode = Schema.RequiredMode.REQUIRED)
        String isbn,

        @Schema(description = "리뷰 내용. 내용 없이 평점만 남긴 리뷰는 빈 문자열이다.", example = "재미있게 읽었습니다.", requiredMode = Schema.RequiredMode.REQUIRED)
        String content,

        @Schema(description = "스포일러 포함 여부", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean spoiler,

        @Schema(description = "작성 위치의 위도. 위치를 남기지 않은 리뷰는 null이다.", example = "37.567", requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Double lat,

        @Schema(description = "작성 위치의 경도. 위치를 남기지 않은 리뷰는 null이다.", example = "126.9785", requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable Double lon,

        @Schema(description = "평점(0~5)", example = "4.5", requiredMode = Schema.RequiredMode.REQUIRED)
        double point,

        @Schema(description = "로그인한 사용자가 쓴 리뷰면 true. 유효한 토큰이 없으면 false", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean writer,

        @Schema(description = "작성 시각(한국 시간, ISO 8601). 기록이 없는 오래된 리뷰는 null이다.", example = "2024-08-25T10:00:00+09:00", requiredMode = Schema.RequiredMode.REQUIRED)
        @Nullable ZonedDateTime createdAt
) {
    public ReviewResponseDTO {
        createdAt = createdAt == null ? null : createdAt.withZoneSameInstant(ZoneId.of("Asia/Seoul"));
    }
}
