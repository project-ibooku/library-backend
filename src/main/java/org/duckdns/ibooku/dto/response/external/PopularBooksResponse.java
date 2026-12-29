package org.duckdns.ibooku.dto.response.external;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** 문서용 스키마. 서버는 외부 API의 JSON을 그대로 전달하므로 이 타입으로 변환하지 않는다. */
@Schema(description = "도서관 정보나루 인기 대출 도서 조회 결과. 값과 필드는 정보나루가 정하며, 값이 없는 필드는 빠질 수 있다.")
public record PopularBooksResponse(
        @Schema(description = "조회 결과", requiredMode = Schema.RequiredMode.REQUIRED)
        PopularBooksResult response
) {
    @Schema(description = "조회 결과")
    public record PopularBooksResult(
            @Schema(description = "정보나루에 전달된 조회 조건")
            PopularBooksPeriod request,

            @Schema(description = "응답에 담긴 도서 수", example = "1")
            int resultNum,

            @Schema(description = "조건에 맞는 전체 도서 수", example = "1")
            int numFound,

            @Schema(description = "인기 도서(최대 10건). 없으면 빈 배열", requiredMode = Schema.RequiredMode.REQUIRED)
            List<PopularBookEntry> docs
    ) {
    }

    @Schema(description = "조회 조건")
    public record PopularBooksPeriod(
            @Schema(description = "시작일", example = "2024-07-01")
            String startDt,

            @Schema(description = "종료일", example = "2024-07-31")
            String endDt,

            @Schema(description = "현재 쪽", example = "1")
            int pageNo,

            @Schema(description = "한 쪽의 도서 수", example = "10")
            int pageSize
    ) {
    }

    @Schema(description = "도서 항목")
    public record PopularBookEntry(
            @Schema(description = "도서")
            PopularBook doc
    ) {
    }

    @Schema(description = "인기 도서")
    public record PopularBook(
            @Schema(description = "순번", example = "1")
            int no,

            @Schema(description = "순위", example = "1")
            String ranking,

            @Schema(description = "도서 제목", example = "가짜 인기 도서")
            String bookname,

            @Schema(description = "저자", example = "가짜 저자")
            String authors,

            @Schema(description = "출판사", example = "가짜 출판사")
            String publisher,

            @Schema(description = "출판 연도", example = "2024")
            String publication_year,

            @Schema(description = "13자리 ISBN", example = "9788936434267")
            String isbn13,

            @Schema(description = "ISBN 부가 기호", example = "03810")
            String addition_symbol,

            @Schema(description = "권")
            String vol,

            @Schema(description = "주제 분류 번호", example = "813.7")
            String class_no,

            @Schema(description = "주제 분류 이름", example = "문학")
            String class_nm,

            @Schema(description = "대출 횟수", example = "100")
            String loan_count,

            @Schema(description = "표지 이미지 주소", example = "https://example.com/cover.jpg")
            String bookImageURL,

            @Schema(description = "정보나루 도서 상세 페이지 주소", example = "https://example.com/book/1")
            String bookDtlUrl
    ) {
    }
}
