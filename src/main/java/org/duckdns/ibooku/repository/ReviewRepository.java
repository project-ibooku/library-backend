package org.duckdns.ibooku.repository;

import org.duckdns.ibooku.entity.review.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    // 작성자 정보를 항상 함께 쓰므로 한 번에 조회한다.
    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn ORDER BY r.id DESC")
    List<Review> findReviewsByIsbnOrderByIdDesc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn AND r.spoiler = false ORDER BY r.id DESC")
    List<Review> findReviewsByIsbnAndIsSpoilerNoneOrderByIdDesc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn ORDER BY r.point DESC, r.id DESC")
    List<Review> findReviewsByIsbnOrderByPointDesc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn AND r.spoiler = false ORDER BY r.point DESC, r.id DESC")
    List<Review> findReviewsByIsbnAndIsSpoilerNoneOrderByPointDesc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn ORDER BY r.point ASC, r.id DESC")
    List<Review> findReviewsByIsbnOrderByPointAsc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.isbn = :isbn AND r.spoiler = false ORDER BY r.point ASC, r.id DESC")
    List<Review> findReviewsByIsbnAndIsSpoilerNoneOrderByPointAsc(@Param("isbn") String isbn);

    @Query("SELECT r FROM Review r JOIN FETCH r.user WHERE r.lat BETWEEN :lat - 0.05 AND :lat + 0.05 AND r.lon BETWEEN :lon - 0.05 AND :lon + 0.05 ORDER BY r.id")
    List<Review> findByLatLonRange(@Param("lat") double lat, @Param("lon") double lon);

    @Query(value = "SELECT ROUND(AVG(r.point), 1) FROM review r WHERE r.isbn = :isbn", nativeQuery = true)
    Double findAveragePointByIsbn(@Param("isbn") String isbn);
}
