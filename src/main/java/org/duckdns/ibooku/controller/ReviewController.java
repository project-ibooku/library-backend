package org.duckdns.ibooku.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.duckdns.ibooku.service.review.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/review")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/list")
    public List<ReviewResponseDTO> list(
            @RequestParam @Size(max = 50) String isbn,
            @RequestParam @Size(max = 200) String email,
            @RequestParam boolean isSpoilerNone,
            @RequestParam String sortType) {
        return reviewService.list(isbn, email, isSpoilerNone, sortType);
    }

    @PostMapping("/write")
    public boolean write(@Valid @RequestBody ReviewRequestDTO reviewRequest) {
        reviewService.write(reviewRequest);
        return true;
    }

    @GetMapping("/place")
    public List<ReviewResponseDTO> place(
            @RequestParam @Size(max = 200) String email,
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lon) {
        return reviewService.place(email, lat, lon);
    }
}