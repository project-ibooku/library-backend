package org.duckdns.ibooku.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.dto.request.review.ReviewRequestDTO;
import org.duckdns.ibooku.dto.response.review.ReviewResponseDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_REQUEST;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.UNSUPPORTED_MEDIA_TYPE;

/** 리뷰 API의 주소, 요청 값, 문서를 정의한다. 처리는 ReviewController가 한다. */
@Tag(name = "리뷰", description = "리뷰를 쓰고 도서별 또는 위치별로 조회한다. 본인 확인 없이 요청에 담긴 email을 사용자로 본다.")
@RequestMapping("/review")
public interface ReviewApi {
    @Operation(operationId = "listReviewsByBook", summary = "도서별 리뷰 조회", description = """
            도서에 달린 모든 리뷰를 돌려준다.
            도서 제목과 저자(`bookName`, `bookAuthor`), 작성 위치(`lat`, `lon`)는 항상 null이다.
            """)
    @ApiResponse(responseCode = "200", description = "도서의 리뷰. 없으면 빈 배열", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewResponseDTO.class)), examples = {
            @ExampleObject(name = "도서별 리뷰", value = """
                    [
                      {
                        "id": 1,
                        "email": "de***@example.com",
                        "nickname": "데모일",
                        "bookName": null,
                        "bookAuthor": null,
                        "isbn": "9788936434267",
                        "content": "재미있게 읽었습니다.",
                        "spoiler": false,
                        "lat": null,
                        "lon": null,
                        "point": 4.5,
                        "writer": true,
                        "createdAt": "2024-08-25T10:00:00+09:00"
                      }
                    ]
                    """)
    }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @GetMapping("/list")
    List<ReviewResponseDTO> list(
            @Parameter(description = "도서 ISBN", schema = @Schema(type = "string", example = "9788936434267"))
            @RequestParam @Size(max = 50) String isbn,
            @Parameter(description = "내 이메일. 내가 쓴 리뷰인지(writer) 표시할 때만 쓴다. 로그인하지 않았으면 빈 문자열을 보낸다.", example = "demo1@example.com")
            @RequestParam @Size(max = 200) String email,
            @Parameter(description = "true면 스포일러가 있는 리뷰를 뺀다.", example = "false")
            @RequestParam boolean isSpoilerNone,
            @Parameter(description = "정렬 순서. new는 최신순, asc는 평점 낮은 순, desc는 평점 높은 순이다. 그 밖의 값은 오류 없이 최신순으로 처리한다.",
                    schema = @Schema(type = "string", allowableValues = {"new", "asc", "desc"}, example = "new"))
            @RequestParam String sortType);

    @Operation(operationId = "writeReview", summary = "리뷰 작성", description = """
            가입한 이메일로 리뷰를 쓴다. 같은 도서에 여러 번 쓸 수 있다.
            가입하지 않은 이메일이면 400으로 응답한다.
            """)
    @ApiResponse(responseCode = "200", description = "작성 성공. 항상 true", content = @Content(
            schema = @Schema(type = "boolean"),
            examples = {
                    @ExampleObject(name = "작성 성공", value = "true")
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @PostMapping("/write")
    boolean write(@Valid @RequestBody ReviewRequestDTO reviewRequest);

    @Operation(operationId = "listNearbyReviews", summary = "주변 리뷰 조회", description = """
            위도와 경도가 각각 0.05도(약 5km) 안에서 쓴 리뷰를 먼저 쓴 순서로 돌려준다. 위치를 남기지 않은 리뷰는 나오지 않는다.
            도서 제목과 저자를 조회하지 못하면 오류 대신 빈 문자열로 채운다.
            """)
    @ApiResponse(responseCode = "200", description = "주변 리뷰. 없으면 빈 배열", content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReviewResponseDTO.class)), examples = {
            @ExampleObject(name = "주변 리뷰", value = """
                    [
                      {
                        "id": 1,
                        "email": "de***@example.com",
                        "nickname": "데모일",
                        "bookName": "가짜 도서",
                        "bookAuthor": "가짜 저자",
                        "isbn": "9788936434267",
                        "content": "재미있게 읽었습니다.",
                        "spoiler": false,
                        "lat": 37.567,
                        "lon": 126.9785,
                        "point": 4.5,
                        "writer": true,
                        "createdAt": "2024-08-25T10:00:00+09:00"
                      }
                    ]
                    """)
    }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @GetMapping("/place")
    List<ReviewResponseDTO> place(
            @Parameter(description = "내 이메일. 내가 쓴 리뷰인지(writer) 표시할 때만 쓴다. 로그인하지 않았으면 빈 문자열을 보낸다.", example = "demo1@example.com")
            @RequestParam @Size(max = 200) String email,
            @Parameter(description = "현재 위치의 위도", example = "37.5665")
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @Parameter(description = "현재 위치의 경도", example = "126.978")
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lon);
}
