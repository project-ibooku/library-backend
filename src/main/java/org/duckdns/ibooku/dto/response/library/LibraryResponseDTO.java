package org.duckdns.ibooku.dto.response.library;

import lombok.Builder;

@Builder
public record LibraryResponseDTO(
        int id,
        String name,
        String libCode,
        String address,
        String content,
        String telephone,
        String website,
        Double lat,
        Double lon,
        boolean bookExist,
        Double distance
) {
}
