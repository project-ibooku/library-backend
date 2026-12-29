package org.duckdns.ibooku.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.dto.request.external.PedestrianRouteRequestDTO;
import org.duckdns.ibooku.service.external.ExternalService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "external-controller", description = "인증키가 필요한 외부 API를 대신 호출하고 응답을 그대로 전달한다.")
@ApiResponse(responseCode = "200", description = "외부 API의 JSON 응답", content = @Content(schema = @Schema(type = "object")))
@ApiResponse(responseCode = "400", description = "요청 값 오류", content = @Content)
@ApiResponse(responseCode = "429", description = "호출 한도 초과", content = @Content)
@ApiResponse(responseCode = "502", description = "외부 API 실패 또는 시간 초과", content = @Content)
@RestController
@RequestMapping(value = "/external", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ExternalController {
    private final ExternalService externalService;

    @Operation(summary = "연관 검색어 (국립중앙도서관 제목 검색)")
    @GetMapping("/keywords")
    public String keywords(@RequestParam @NotBlank @Size(max = 100) @Pattern(regexp = "\\P{Cntrl}*") String keyword,
                           HttpServletRequest request) {
        return externalService.keywords(keyword, request.getRemoteAddr()).toString();
    }

    @Operation(summary = "인기 대출 도서 (도서관 정보나루)", description = "기간은 366일 이하여야 한다.")
    @GetMapping("/popular-books")
    public String popularBooks(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDt,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDt,
                               HttpServletRequest request) {
        return externalService.popularBooks(startDt, endDt, request.getRemoteAddr()).toString();
    }

    @Operation(summary = "도보 경로 (TMAP)", description = "X는 경도, Y는 위도다.")
    @PostMapping("/pedestrian-route")
    public String pedestrianRoute(@Valid @RequestBody PedestrianRouteRequestDTO pedestrianRouteRequest, HttpServletRequest request) {
        return externalService.pedestrianRoute(pedestrianRouteRequest, request.getRemoteAddr()).toString();
    }
}
