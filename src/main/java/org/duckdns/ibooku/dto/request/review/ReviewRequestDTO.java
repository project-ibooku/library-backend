package org.duckdns.ibooku.dto.request.review;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequestDTO(
        @NotBlank @Size(max = 200) String email,
        @NotNull @Size(max = 50) String isbn,
        @NotNull @Size(max = 2048) String content,
        boolean spoiler,
        @DecimalMin("0") @DecimalMax("5") double point,
        @DecimalMin("-90") @DecimalMax("90") Double lat,
        @DecimalMin("-180") @DecimalMax("180") Double lon
) {
}
