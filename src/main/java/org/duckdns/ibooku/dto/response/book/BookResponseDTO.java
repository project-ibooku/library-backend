package org.duckdns.ibooku.dto.response.book;

import lombok.Builder;

@Builder
public record BookResponseDTO(
        String name,
        String isbn,
        String image,
        String subject,
        String author,
        String publisher,
        String content,
        Double point
) {
    public BookResponseDTO {
        image = image != null && image.contains("kolis_on") ? "http://cover.nl.go.kr/" + image : image;
    }
}
