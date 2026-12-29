package org.duckdns.ibooku.dto.request.review;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

@Schema(description = "리뷰 작성 요청")
public record ReviewRequestDTO(
        @Schema(description = "작성자 이메일. 보내지 않아도 되며, 보내면 로그인한 사용자의 이메일과 같아야 한다.", example = "demo1@example.com")
        @Nullable @Size(max = 200) String email,

        @Schema(description = "도서 ISBN", example = "9788936434267")
        @NotNull @Size(max = 50) String isbn,

        @Schema(description = "리뷰 내용. 빈 문자열이면 평점만 남긴다.", example = "재미있게 읽었습니다.")
        @NotNull @Size(max = 2048) String content,

        @Schema(description = "스포일러 포함 여부. 보내지 않으면 false", example = "false")
        boolean spoiler,

        @Schema(description = "평점(0~5)", example = "4.5")
        @NotNull @DecimalMin("0") @DecimalMax("5") Double point,

        @Schema(description = "작성 위치의 위도. 위치를 남기지 않으면 null", example = "37.567")
        @Nullable @DecimalMin("-90") @DecimalMax("90") Double lat,

        @Schema(description = "작성 위치의 경도. 위치를 남기지 않으면 null", example = "126.9785")
        @Nullable @DecimalMin("-180") @DecimalMax("180") Double lon
) {
}
