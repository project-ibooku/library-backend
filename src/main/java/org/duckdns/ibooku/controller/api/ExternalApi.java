package org.duckdns.ibooku.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.duckdns.ibooku.dto.request.external.PedestrianRouteRequestDTO;
import org.duckdns.ibooku.dto.response.external.KeywordsResponse;
import org.duckdns.ibooku.dto.response.external.PedestrianRouteResponse;
import org.duckdns.ibooku.dto.response.external.PopularBooksResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_GATEWAY;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.BAD_REQUEST;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.TOO_MANY_REQUESTS;
import static org.duckdns.ibooku.config.OpenAPI30Configuration.UNSUPPORTED_MEDIA_TYPE;

/** 외부 API 중계 API의 주소, 요청 값, 문서를 정의한다. 처리는 ExternalController가 한다. */
@Tag(name = "외부 API 중계", description = "인증키가 필요한 외부 API를 서버가 대신 호출하고 JSON 응답을 필드 이름 그대로 전달한다. 응답에서 인증키는 지운다.")
@RequestMapping(path = "/external", produces = MediaType.APPLICATION_JSON_VALUE)
public interface ExternalApi {
    @Operation(operationId = "getRelatedKeywords", summary = "연관 검색어 조회", description = """
            국립중앙도서관에서 제목에 검색어가 들어간 자료를 최대 10건 찾는다.
            1분에 IP마다 60번, 서버 전체에서 600번까지 호출할 수 있다.
            """)
    @ApiResponse(responseCode = "200", description = "국립중앙도서관의 JSON 응답", content = @Content(schema = @Schema(implementation = KeywordsResponse.class)))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @GetMapping("/keywords")
    String keywords(
            @Parameter(description = "검색어. 공백만 있거나 제어 문자가 있으면 400이다.", example = "역사")
            @RequestParam @NotBlank @Size(min = 1, max = 100) @Pattern(regexp = "^[^\\x00-\\x1F\\x7F]*$", message = "제어 문자는 쓸 수 없습니다") String keyword,
            HttpServletRequest request);

    @Operation(operationId = "getPopularBooks", summary = "인기 대출 도서 조회", description = """
            도서관 정보나루에서 기간 안에 많이 대출된 도서를 최대 10건 조회한다. 같은 기간의 결과는 10분 동안 캐시한다.
            시작일은 2000-01-01 이후, 종료일은 내일(한국 시간) 이전이어야 하고 두 날짜의 차이는 366일 이하여야 한다.
            1분에 IP마다 30번까지 호출할 수 있다. 캐시에 없는 조회는 서버 전체에서 1분에 60번까지다.
            """)
    @ApiResponse(responseCode = "200", description = "도서관 정보나루의 JSON 응답", content = @Content(schema = @Schema(implementation = PopularBooksResponse.class)))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @GetMapping("/popular-books")
    String popularBooks(
            @Parameter(description = "시작일(yyyy-MM-dd). 2000-01-01부터", example = "2024-07-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDt,
            @Parameter(description = "종료일(yyyy-MM-dd). 시작일과 같거나 그 뒤", example = "2024-07-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDt,
            HttpServletRequest request);

    @Operation(operationId = "getPedestrianRoute", summary = "도보 경로 조회", description = """
            TMAP에서 출발지부터 도착지까지의 도보 경로를 조회한다. 좌표는 X가 경도, Y가 위도다.
            1분에 IP마다 10번, 서버 전체에서 100번까지 호출할 수 있다.
            """)
    @ApiResponse(responseCode = "200", description = "TMAP의 JSON 응답", content = @Content(
            schema = @Schema(implementation = PedestrianRouteResponse.class),
            examples = {
                @ExampleObject(name = "도보 경로", value = """
                        {
                          "type": "FeatureCollection",
                          "features": [
                            {
                              "type": "Feature",
                              "geometry": {"type": "Point", "coordinates": [126.978, 37.5665]},
                              "properties": {"totalDistance": 100, "totalTime": 60, "index": 0, "pointIndex": 0, "description": "가짜 경로 안내", "turnType": 200, "pointType": "SP"}
                            },
                            {
                              "type": "Feature",
                              "geometry": {"type": "LineString", "coordinates": [[126.978, 37.5665], [126.99, 37.58]]},
                              "properties": {"index": 1, "lineIndex": 0, "description": "가짜 구간", "distance": 100, "time": 60, "roadType": 0, "categoryRoadType": 0}
                            }
                          ]
                        }
                        """)
            }))
    @ApiResponse(responseCode = "400", ref = BAD_REQUEST)
    @ApiResponse(responseCode = "415", ref = UNSUPPORTED_MEDIA_TYPE)
    @ApiResponse(responseCode = "429", ref = TOO_MANY_REQUESTS)
    @ApiResponse(responseCode = "502", ref = BAD_GATEWAY)
    @PostMapping("/pedestrian-route")
    String pedestrianRoute(@Valid @RequestBody PedestrianRouteRequestDTO pedestrianRouteRequest, HttpServletRequest request);
}
