package org.duckdns.ibooku.dto.request.review;

/** 리뷰 정렬 순서. 요청에서는 대소문자를 구분하지 않는다. */
public enum SortType {
    /** 최신순 */
    NEW,
    /** 평점 낮은 순 */
    ASC,
    /** 평점 높은 순 */
    DESC
}
