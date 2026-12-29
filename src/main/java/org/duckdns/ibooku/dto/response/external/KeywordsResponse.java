package org.duckdns.ibooku.dto.response.external;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** 문서용 스키마. 서버는 외부 API의 JSON을 그대로 전달하므로 이 타입으로 변환하지 않는다. */
@Schema(description = "국립중앙도서관 소장자료 제목 검색 결과. 값과 필드는 국립중앙도서관이 정하며, 값이 없는 필드는 빠질 수 있다.")
public record KeywordsResponse(
        @Schema(description = "검색된 전체 자료 수", example = "1")
        int total,

        @Schema(description = "검색어", example = "역사")
        String kwd,

        @Schema(description = "현재 쪽", example = "1")
        int pageNum,

        @Schema(description = "한 쪽의 자료 수", example = "10")
        int pageSize,

        @Schema(description = "카테고리", example = "도서")
        String category,

        @Schema(description = "정렬 기준")
        String sort,

        @Schema(description = "검색된 자료(최대 10건). 결과가 없으면 null일 수 있다.")
        @Nullable List<KeywordItem> result
) {
    @Schema(description = "국립중앙도서관 소장자료")
    public record KeywordItem(
            @Schema(description = "제목", example = "가짜 도서")
            String titleInfo,

            @Schema(description = "자료 유형", example = "도서")
            String typeName,

            @Schema(description = "자료 유형 코드")
            String typeCode,

            @Schema(description = "저작자", example = "가짜 저자")
            String authorInfo,

            @Schema(description = "발행자", example = "가짜 출판사")
            String pubInfo,

            @Schema(description = "발행 연도", example = "2024")
            String pubYearInfo,

            @Schema(description = "자료가 있는 위치(본관)")
            String placeInfo,

            @Schema(description = "자료 위치 이름")
            String manageName,

            @Schema(description = "메뉴 이름")
            String menuName,

            @Schema(description = "매체 구분")
            String mediaName,

            @Schema(description = "제어 번호")
            String controlNo,

            @Schema(description = "청구 기호")
            String callNo,

            @Schema(description = "분류 번호")
            String classNo,

            @Schema(description = "한국십진분류 대분류 코드", example = "8")
            String kdcCode1s,

            @Schema(description = "한국십진분류 대분류 이름", example = "문학")
            String kdcName1s,

            @Schema(description = "ISBN. 여러 개면 공백으로 구분된다.", example = "9788936434267")
            String isbn,

            @Schema(description = "표지 이미지 경로")
            String imageUrl,

            @Schema(description = "자료 고유 키")
            String id,

            @Schema(description = "국립중앙도서관 상세 페이지 경로")
            String detailLink,

            @Schema(description = "원문 링크")
            String orgLink,

            @Schema(description = "원문 유무. Y는 있음, N은 없음", example = "N")
            String docYn,

            @Schema(description = "저작권 유무")
            String licYn,

            @Schema(description = "저작권 설명")
            String licText,

            @Schema(description = "비치일")
            String regDate
    ) {
    }
}
