package org.duckdns.ibooku.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.dto.response.library.LibraryResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_REQUEST;

/** 도서관 API의 주소, 요청 값, 문서를 정의한다. 처리는 LibraryController가 한다. */
@Tag(name = "도서관", description = "주변 도서관과 대출 가능 여부를 조회한다.")
@RequestMapping("/library")
public interface LibraryApi {
    @Operation(operationId = "listNearbyLibraries", summary = "주변 도서관과 대출 가능 여부 조회", description = """
            위도와 경도가 각각 0.05도(약 5km) 안에 있는 도서관을 가까운 순서로 돌려준다.
            대출 가능 여부는 정보나루에서 가져온다. 확인하지 못한 도서관도 빼지 않고 `loanStatus`를 `UNKNOWN`으로 표시한다.
            """)
    @ApiResponse(responseCode = "200", description = "주변 도서관. 없으면 빈 배열")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @GetMapping("/list")
    List<LibraryResponseDTO> list(
            @Parameter(description = "도서 ISBN", schema = @Schema(type = "string", example = "9788936434267"))
            @RequestParam @Size(max = 50) String isbn,
            @Parameter(description = "현재 위치의 위도", example = "37.5665")
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @Parameter(description = "현재 위치의 경도", example = "126.978")
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lon);
}
