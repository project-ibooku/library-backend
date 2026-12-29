package org.duckdns.ibooku.controller;

import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.LibraryApi;
import org.duckdns.ibooku.dto.response.library.LibraryResponseDTO;
import org.duckdns.ibooku.service.library.LibraryService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class LibraryController implements LibraryApi {
    private final LibraryService libraryService;

    @Override
    public List<LibraryResponseDTO> list(String isbn, double lat, double lon) {
        return libraryService.list(isbn, lat, lon);
    }

//    @GetMapping("/insert")
//    public String insert() {
//        return libraryService.insert();
//    }
}
