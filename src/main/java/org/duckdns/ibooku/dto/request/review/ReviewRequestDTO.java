package org.duckdns.ibooku.dto.request.review;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@ToString
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewRequestDTO {
    @NotBlank
    @Size(max = 200)
    private String email;

    @NotNull
    @Size(max = 50)
    private String isbn;

    @NotNull
    @Size(max = 2048)
    private String content;

    private boolean spoiler;
    @DecimalMin("0")
    @DecimalMax("5")
    private double point;

    @DecimalMin("-90")
    @DecimalMax("90")
    private Double lat;

    @DecimalMin("-180")
    @DecimalMax("180")
    private Double lon;

    @Builder
    public ReviewRequestDTO(String email, String isbn, String content, boolean spoiler, double point, Double lat, Double lon) {
        this.email = email;
        this.isbn = isbn;
        this.content = content;
        this.spoiler = spoiler;
        this.point = point;
        this.lat = lat;
        this.lon = lon;
    }
}