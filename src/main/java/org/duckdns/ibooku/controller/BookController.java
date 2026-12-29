package org.duckdns.ibooku.controller;

import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.BookApi;
import org.duckdns.ibooku.dto.response.book.BookResponseDTO;
import org.duckdns.ibooku.service.book.BookService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookController implements BookApi {
    private final BookService bookService;

    @Override
    public List<BookResponseDTO> search(String keyword) {
        return bookService.search(keyword);
    }

    @Override
    public BookResponseDTO info(String isbn) {
        return bookService.info(isbn);
    }
}
