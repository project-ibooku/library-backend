package org.duckdns.ibooku.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.dto.response.book.BookResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_GATEWAY;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_REQUEST;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.BOOK_NOT_FOUND;

/** 도서 API의 주소, 요청 값, 문서를 정의한다. 처리는 BookController가 한다. */
@Tag(name = "도서", description = "국립중앙도서관과 도서관 정보나루로 도서를 조회한다.")
@RequestMapping("/book")
public interface BookApi {
    @Operation(operationId = "searchBooks", summary = "도서 검색", description = """
            국립중앙도서관에서 도서를 검색하고 표지, 소개, 평균 평점을 함께 돌려준다. 최대 30건이다.
            표지와 소개는 도서관 정보나루에서 가져온다. 정보나루 조회에 실패하면 국립중앙도서관의 기본 정보로 응답한다.
            """)
    @ApiResponse(responseCode = "200", description = "검색된 도서. 없으면 빈 배열")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @GetMapping("/search")
    List<BookResponseDTO> search(
            @Parameter(description = "검색어", example = "역사")
            @RequestParam @Size(max = 200) String keyword);

    @Operation(operationId = "getBookByIsbn", summary = "ISBN으로 도서 조회", description = """
            ISBN이 일치하는 도서 한 권을 돌려준다.
            도서를 찾지 못하면 404(`BOOK_NOT_FOUND`)로 응답한다.
            """)
    @ApiResponse(responseCode = "200", description = "도서 정보")
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = BOOK_NOT_FOUND)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @GetMapping("/info")
    BookResponseDTO info(
            @Parameter(description = "도서 ISBN", schema = @Schema(type = "string", example = "9788936434267"))
            @RequestParam @Size(max = 50) String isbn);
}
