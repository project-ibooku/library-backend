package org.duckdns.ibooku.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.ReviewApi;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.request.review.SortType;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.duckdns.ibooku.service.review.ReviewService;
import org.duckdns.ibooku.service.user.AccessTokenService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController implements ReviewApi {
    private final ReviewService reviewService;
    private final AccessTokenService accessTokenService;

    @Override
    public List<ReviewResponseDTO> list(String isbn, String email, boolean isSpoilerNone, SortType sortType, HttpServletRequest request) {
        return reviewService.list(isbn, accessTokenService.findUserId(request), isSpoilerNone, sortType);
    }

    @Override
    public boolean write(ReviewRequestDTO reviewRequest, Jwt token) {
        reviewService.write(reviewRequest, AccessTokenService.userId(token));
        return true;
    }

    @Override
    public List<ReviewResponseDTO> place(String email, double lat, double lon, HttpServletRequest request) {
        return reviewService.place(accessTokenService.findUserId(request), lat, lon);
    }
}
