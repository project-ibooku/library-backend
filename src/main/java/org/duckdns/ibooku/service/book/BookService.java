package org.duckdns.ibooku.service.book;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.ExternalApiException;
import org.duckdns.ibooku.client.LibraryBigdataClient;
import org.duckdns.ibooku.client.NationalLibraryClient;
import org.duckdns.ibooku.dto.response.book.BookResponseDTO;
import org.duckdns.ibooku.error.ApiException;
import org.duckdns.ibooku.error.ErrorCode;
import org.duckdns.ibooku.repository.ReviewRepository;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {
    private final NationalLibraryClient nationalLibraryClient;
    private final LibraryBigdataClient libraryBigdataClient;
    private final ReviewRepository reviewRepository;

    public List<BookResponseDTO> search(String keyword) {
        List<BookResponseDTO> books = new ArrayList<>();
        boolean detailAvailable = true;

        for (JsonElement element : nationalLibraryClient.searchByKeyword(keyword)) {
            JsonObject book = element.getAsJsonObject();
            JsonObject detail = null;

            // 상세 조회가 한 번 실패하면 남은 도서마다 타임아웃을 기다리지 않도록 기본 정보만 채운다.
            if (detailAvailable) {
                try {
                    detail = findDetail(isbnOf(book));
                } catch (ExternalApiException e) {
                    detailAvailable = false;
                }
            }
            books.add(toResponse(book, detail));
        }

        return books;
    }

    public BookResponseDTO info(String searchIsbn) {
        JsonArray result = nationalLibraryClient.searchByIsbn(searchIsbn);
        if (result.isEmpty()) {
            throw new ApiException(ErrorCode.BOOK_NOT_FOUND);
        }

        JsonObject book = result.get(0).getAsJsonObject();
        JsonObject detail = null;
        try {
            detail = findDetail(isbnOf(book));
        } catch (ExternalApiException e) {
            log.warn("도서 상세 조회에 실패해 기본 정보만 응답합니다.");
        }
        return toResponse(book, detail);
    }

    /** 국립중앙도서관은 ISBN 여러 개를 공백으로 구분해 준다. 첫 번째 값을 쓴다. */
    private String isbnOf(JsonObject book) {
        return JSONUtils.getString(book, "isbn").strip().split("\\s+")[0];
    }

    /** 도서관 정보나루의 도서 상세 정보. 없으면 null */
    private JsonObject findDetail(String isbn) {
        if (isbn.isEmpty()) {
            return null;
        }
        if (libraryBigdataClient.bookDetail(isbn).get("detail") instanceof JsonArray details
                && !details.isEmpty()
                && details.get(0).getAsJsonObject().get("book") instanceof JsonObject detail) {
            return detail;
        }
        return null;
    }

    private BookResponseDTO toResponse(JsonObject book, JsonObject detail) {
        String isbn = isbnOf(book);

        return BookResponseDTO.builder()
                .name(JSONUtils.getString(book, "titleInfo"))
                .isbn(isbn)
                .image(detail == null ? JSONUtils.getString(book, "imageUrl") : JSONUtils.getString(detail, "bookImageURL"))
                .subject(JSONUtils.getString(book, "kdcName1s"))
                .author(JSONUtils.getString(book, "authorInfo"))
                .publisher(JSONUtils.getString(book, "pubInfo"))
                .content(detail == null ? "" : JSONUtils.getString(detail, "description"))
                .point(reviewRepository.findAveragePointByIsbn(isbn))
                .build();
    }
}
