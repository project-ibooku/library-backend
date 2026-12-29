package org.duckdns.ibooku.service.review;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.client.ExternalApiException;
import org.duckdns.ibooku.client.NationalLibraryClient;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.duckdns.ibooku.entity.review.Review;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.repository.ReviewRepository;
import org.duckdns.ibooku.repository.UserRepository;
import org.duckdns.ibooku.util.JSONUtils;
import org.duckdns.ibooku.util.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final NationalLibraryClient nationalLibraryClient;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public List<ReviewResponseDTO> list(String isbn, String email, boolean isSpoilerNone, String sortType) {
        List<Review> reviews;

        switch(sortType) {
            case "desc":
                if (isSpoilerNone == false) {
                    reviews = reviewRepository.findReviewsByIsbnOrderByPointDesc(isbn);
                } else {
                    reviews = reviewRepository.findReviewsByIsbnAndIsSpoilerNoneOrderByPointDesc(isbn);
                }
                break;
            case "asc":
                if (isSpoilerNone == false) {
                    reviews = reviewRepository.findReviewsByIsbnOrderByPointAsc(isbn);
                } else {
                    reviews = reviewRepository.findReviewsByIsbnAndIsSpoilerNoneOrderByPointAsc(isbn);
                }
                break;
            case "new":
            default:
                if (isSpoilerNone == false) {
                    reviews = reviewRepository.findReviewsByIsbnOrderByIdDesc(isbn);
                } else {
                    reviews = reviewRepository.findReviewsByIsbnAndIsSpoilerNoneOrderByIdDesc(isbn);
                }
                break;
        }

        return reviews.stream()
                .map(review -> ReviewResponseDTO.builder()
                        .id(review.getId())
                        .point(review.getPoint())
                        .email(StringUtils.maskEmail(review.getUser().getEmail()))
                        .isbn(review.getIsbn())
                        .nickname(review.getUser().getNickname())
                        .content(review.getContent())
                        .spoiler(review.isSpoiler())
                        .createdAt(review.getCreatedAt())
                        .isWriter(review.getUser().getEmail().equals(email) ? true : false)
                        .build())
                .collect(Collectors.toList());
    }

    public void write(ReviewRequestDTO reviewRequest) {
        User user = userRepository.findFirstByEmailOrderByIdAsc(reviewRequest.getEmail());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "가입되지 않은 사용자입니다.");
        }

        Review review = Review.builder()
                .user(user)
                .isbn(reviewRequest.getIsbn())
                .content(reviewRequest.getContent())
                .lat(reviewRequest.getLat())
                .lon(reviewRequest.getLon())
                .point(reviewRequest.getPoint())
                .spoiler(reviewRequest.isSpoiler())
                .build();

        reviewRepository.save(review);
    }

    public List<ReviewResponseDTO> place(String email, double lat, double lon) {
        // 같은 도서는 한 번만 조회한다.
        Map<String, JsonObject> books = new HashMap<>();
        boolean bookAvailable = true;
        List<ReviewResponseDTO> responses = new ArrayList<>();

        for (Review review : reviewRepository.findByLatLonRange(lat, lon)) {
            String isbn = review.getIsbn();

            // 도서 조회에 실패해도 리뷰는 보여준다. 이때 도서 제목과 저자는 빈 문자열이다.
            if (bookAvailable && isbn != null && !isbn.isBlank() && !books.containsKey(isbn)) {
                try {
                    JsonArray result = nationalLibraryClient.searchByIsbn(isbn);
                    books.put(isbn, result.isEmpty() ? new JsonObject() : result.get(0).getAsJsonObject());
                } catch (ExternalApiException e) {
                    bookAvailable = false;
                }
            }
            JsonObject book = books.getOrDefault(isbn, new JsonObject());

            responses.add(ReviewResponseDTO.builder()
                    .id(review.getId())
                    .point(review.getPoint())
                    .email(StringUtils.maskEmail(review.getUser().getEmail()))
                    .bookName(JSONUtils.getString(book, "titleInfo"))
                    .bookAuthor(JSONUtils.getString(book, "authorInfo"))
                    .isbn(review.getIsbn())
                    .nickname(review.getUser().getNickname())
                    .content(review.getContent())
                    .lat(review.getLat())
                    .lon(review.getLon())
                    .spoiler(review.isSpoiler())
                    .createdAt(review.getCreatedAt())
                    .isWriter(review.getUser().getEmail().equals(email))
                    .build());
        }

        return responses;
    }
}
