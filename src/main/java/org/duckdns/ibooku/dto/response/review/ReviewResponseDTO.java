package org.duckdns.ibooku.dto.response.review;

import lombok.Builder;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@Builder
public record ReviewResponseDTO(
        int id,
        String email,
        String nickname,
        String bookName,
        String bookAuthor,
        String isbn,
        String content,
        boolean spoiler,
        Double lat,
        Double lon,
        double point,
        boolean writer,
        ZonedDateTime createdAt
) {
    public ReviewResponseDTO {
        createdAt = createdAt.withZoneSameInstant(ZoneId.of("Asia/Seoul"));
    }
}
