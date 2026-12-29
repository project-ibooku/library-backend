package org.duckdns.ibooku.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.duckdns.ibooku.controller.api.ExternalApi;
import org.duckdns.ibooku.dto.request.external.PedestrianRouteRequestDTO;
import org.duckdns.ibooku.service.external.ExternalService;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class ExternalController implements ExternalApi {
    private final ExternalService externalService;

    @Override
    public String keywords(String keyword, HttpServletRequest request) {
        return externalService.keywords(keyword, request.getRemoteAddr()).toString();
    }

    @Override
    public String popularBooks(LocalDate startDt, LocalDate endDt, HttpServletRequest request) {
        return externalService.popularBooks(startDt, endDt, request.getRemoteAddr()).toString();
    }

    @Override
    public String pedestrianRoute(PedestrianRouteRequestDTO pedestrianRouteRequest, HttpServletRequest request) {
        return externalService.pedestrianRoute(pedestrianRouteRequest, request.getRemoteAddr()).toString();
    }
}
