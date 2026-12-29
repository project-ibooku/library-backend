package org.duckdns.ibooku.service.book;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.LibraryBigdataClient;
import org.duckdns.ibooku.client.NationalLibraryClient;
import org.duckdns.ibooku.dto.response.book.BookResponseDTO;
import org.duckdns.ibooku.repository.ReviewRepository;
import org.duckdns.ibooku.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BookService {
    private final NationalLibraryClient nationalLibraryClient;
    private final LibraryBigdataClient libraryBigdataClient;
    private final ReviewRepository reviewRepository;

    public List<BookResponseDTO> search(String keyword) {
        List<BookResponseDTO> books = new ArrayList<>();


        try {

            JsonArray result = nationalLibraryClient.searchByKeyword(keyword);

            for (Object o: result) {
                JsonObject book = (JsonObject) o;

                String name = book.get("titleInfo").getAsString();

                String[] isbnArray = book.get("isbn").getAsString().split(" ");
                String isbn = isbnArray.length == 0 ? "" : isbnArray[0];
                String image = book.get("imageUrl").getAsString();
                String subject = book.get("kdcName1s").getAsString();
                String author = book.get("authorInfo").getAsString();
                String publisher = book.get("pubInfo").getAsString();
                String content = "";
                Double point = reviewRepository.findAveragePointByIsbn(isbn);

                if (StringUtils.isNotNullOrEmpty(isbn)) {
                    JsonObject response = libraryBigdataClient.bookDetail(isbn);
                    JsonArray details = response.getAsJsonArray("detail");

                    if (details != null) {
                        for (Object obj: details) {
                            JsonObject detail = (JsonObject) obj;
                            JsonObject bookDetail = detail.getAsJsonObject("book");

                            image = bookDetail.get("bookImageURL").getAsString();
                            content = bookDetail.get("description").getAsString();

                            break;
                        }
                    }
                }

                books.add(BookResponseDTO.builder()
                                .name(name)
                                .isbn(isbn)
                                .image(image)
                                .subject(subject)
                                .author(author)
                                .publisher(publisher)
                                .content(content)
                                .point(point)
                        .build());
            }

            return books;
        } catch(Exception e) {
            e.printStackTrace();
            log.error("통신 오류가 발생했습니다.");
            throw new RuntimeException();
        }
    }

    public BookResponseDTO info(String searchIsbn) {

        try {

            JsonArray result = nationalLibraryClient.searchByIsbn(searchIsbn);

            for (Object o: result) {
                JsonObject book = (JsonObject) o;

                String name = book.get("titleInfo").getAsString();

                String[] isbnArray = book.get("isbn").getAsString().split(" ");
                String isbn = isbnArray.length == 0 ? "" : isbnArray[0];
                String image = book.get("imageUrl").getAsString();
                String subject = book.get("kdcName1s").getAsString();
                String author = book.get("authorInfo").getAsString();
                String publisher = book.get("pubInfo").getAsString();
                String content = "";
                Double point = reviewRepository.findAveragePointByIsbn(isbn);

                if (StringUtils.isNotNullOrEmpty(isbn)) {
                    JsonObject response = libraryBigdataClient.bookDetail(isbn);
                    JsonArray details = response.getAsJsonArray("detail");

                    for (Object obj: details) {
                        JsonObject detail = (JsonObject) obj;
                        JsonObject bookDetail = detail.getAsJsonObject("book");

                        image = bookDetail.get("bookImageURL").getAsString();
                        content = bookDetail.get("description").getAsString();

                        break;
                    }
                }

                return BookResponseDTO.builder()
                        .name(name)
                        .isbn(isbn)
                        .image(image)
                        .subject(subject)
                        .author(author)
                        .publisher(publisher)
                        .content(content)
                        .point(point)
                        .build();
            }
        } catch(Exception e) {
            e.printStackTrace();
            log.error("통신 오류가 발생했습니다.");
            throw new RuntimeException();
        }

        return null;
    }
}
