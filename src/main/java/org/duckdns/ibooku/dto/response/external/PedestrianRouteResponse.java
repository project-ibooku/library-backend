package org.duckdns.ibooku.dto.response.external;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** 문서용 스키마. 서버는 외부 API의 JSON을 그대로 전달하므로 이 타입으로 변환하지 않는다. */
@Schema(description = "TMAP 보행자 경로 조회 결과(GeoJSON FeatureCollection). 값과 필드는 TMAP이 정하며, 값이 없는 필드는 빠질 수 있다.")
public record PedestrianRouteResponse(
        @Schema(description = "GeoJSON 종류", example = "FeatureCollection")
        String type,

        @Schema(description = "이동 순서대로 정렬된 안내 지점과 구간", requiredMode = Schema.RequiredMode.REQUIRED)
        List<RouteFeature> features
) {
    @Schema(description = "GeoJSON Feature. 안내 지점은 Point, 이동 구간은 LineString이다.")
    public record RouteFeature(
            @Schema(description = "GeoJSON 종류", example = "Feature")
            String type,

            @Schema(description = "위치")
            RouteGeometry geometry,

            @Schema(description = "안내 정보. 지점과 구간에 따라 담기는 필드가 다르다.")
            RouteProperties properties
    ) {
    }

    @Schema(description = "GeoJSON 도형", oneOf = {RoutePoint.class, RouteLineString.class})
    public interface RouteGeometry {
    }

    @Schema(description = "안내 지점의 좌표")
    public record RoutePoint(
            @Schema(description = "GeoJSON 종류", allowableValues = "Point", requiredMode = Schema.RequiredMode.REQUIRED)
            String type,

            @Schema(description = "[경도, 위도]", example = "[126.978, 37.5665]", requiredMode = Schema.RequiredMode.REQUIRED)
            List<Double> coordinates
    ) {
    }

    @Schema(description = "이동 구간의 좌표")
    public record RouteLineString(
            @Schema(description = "GeoJSON 종류", allowableValues = "LineString", requiredMode = Schema.RequiredMode.REQUIRED)
            String type,

            @Schema(description = "[경도, 위도]의 목록", example = "[[126.978, 37.5665], [126.99, 37.58]]", requiredMode = Schema.RequiredMode.REQUIRED)
            List<List<Double>> coordinates
    ) {
    }

    @Schema(description = "안내 정보")
    public record RouteProperties(
            @Schema(description = "전체 거리(m). 출발지 항목에만 있다.", example = "100")
            int totalDistance,

            @Schema(description = "전체 예상 시간(초). 출발지 항목에만 있다.", example = "60")
            int totalTime,

            @Schema(description = "경로에서의 순서", example = "0")
            int index,

            @Schema(description = "안내 지점의 순서. Point에만 있다.", example = "0")
            int pointIndex,

            @Schema(description = "구간의 순서. LineString에만 있다.", example = "0")
            int lineIndex,

            @Schema(description = "지점이나 도로 이름")
            String name,

            @Schema(description = "안내 문구", example = "가짜 경로 안내")
            String description,

            @Schema(description = "방면 이름")
            String direction,

            @Schema(description = "교차로 이름")
            String intersectionName,

            @Schema(description = "가까운 장소 이름")
            String nearPoiName,

            @Schema(description = "가까운 장소의 경도(문자열)", example = "0.0")
            String nearPoiX,

            @Schema(description = "가까운 장소의 위도(문자열)", example = "0.0")
            String nearPoiY,

            @Schema(description = "회전 안내 코드. 코드의 뜻은 TMAP 문서를 따른다.", example = "200")
            int turnType,

            @Schema(description = "안내 지점 종류 코드. 코드의 뜻은 TMAP 문서를 따른다.", example = "SP")
            String pointType,

            @Schema(description = "구간 시설물 코드. 코드의 뜻은 TMAP 문서를 따른다.")
            String facilityType,

            @Schema(description = "구간 시설물 이름")
            String facilityName,

            @Schema(description = "구간 거리(m)", example = "100")
            int distance,

            @Schema(description = "구간 예상 시간(초)", example = "60")
            int time,

            @Schema(description = "도로 종류 코드. 코드의 뜻은 TMAP 문서를 따른다.", example = "0")
            int roadType,

            @Schema(description = "도로 분류 코드. 코드의 뜻은 TMAP 문서를 따른다.", example = "0")
            int categoryRoadType
    ) {
    }
}
