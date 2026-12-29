package org.duckdns.ibooku.controller;

import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.ReviewApi;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.duckdns.ibooku.service.review.ReviewService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController implements ReviewApi {
    private final ReviewService reviewService;

    @Override
    public List<ReviewResponseDTO> list(String isbn, String email, boolean isSpoilerNone, String sortType) {
        return reviewService.list(isbn, email, isSpoilerNone, sortType);
    }

    @Override
    public boolean write(ReviewRequestDTO reviewRequest) {
        reviewService.write(reviewRequest);
        return true;
    }

    @Override
    public List<ReviewResponseDTO> place(String email, double lat, double lon) {
        return reviewService.place(email, lat, lon);
    }
}
