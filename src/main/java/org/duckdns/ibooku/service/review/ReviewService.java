package org.duckdns.ibooku.service.review;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.NationalLibraryClient;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.duckdns.ibooku.entity.review.Review;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.repository.ReviewRepository;
import org.duckdns.ibooku.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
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
                        .email(review.getUser().getEmail())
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
        User user = userRepository.findByEmail(reviewRequest.getEmail());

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
        return reviewRepository.findByLatLonRange(lat, lon).stream()
                .map(review -> {
                    String isbn = review.getIsbn();



                    try {

                        JsonArray result = nationalLibraryClient.searchByIsbn(isbn);

                        for (Object o: result) {
                            JsonObject book = (JsonObject) o;

                            String name = book.get("titleInfo").getAsString();
                            String image = book.get("imageUrl").getAsString();
                            String subject = book.get("kdcName1s").getAsString();
                            String author = book.get("authorInfo").getAsString();
                            String publisher = book.get("pubInfo").getAsString();
                            String content = "";
                            Double point = review.getPoint();

                            return ReviewResponseDTO.builder()
                                    .id(review.getId())
                                    .point(review.getPoint())
                                    .email(review.getUser().getEmail())
                                    .bookName(name)
                                    .bookAuthor(author)
                                    .isbn(review.getIsbn())
                                    .nickname(review.getUser().getNickname())
                                    .content(review.getContent())
                                    .lat(review.getLat())
                                    .lon(review.getLon())
                                    .spoiler(review.isSpoiler())
                                    .createdAt(review.getCreatedAt())
                                    .isWriter(review.getUser().getEmail().equals(email) ? true : false)
                                    .build();
                        }
                    } catch(Exception e) {
                        e.printStackTrace();
                        log.error("통신 오류가 발생했습니다.");
                        throw new RuntimeException();
                    }

                    return null;
                })
                .collect(Collectors.toList());
    }
}
