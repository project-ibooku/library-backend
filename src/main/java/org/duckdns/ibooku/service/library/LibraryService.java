package org.duckdns.ibooku.service.library;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.ExternalApiException;
import org.duckdns.ibooku.client.LibraryBigdataClient;
import org.duckdns.ibooku.dto.response.library.LibraryResponseDTO;
import org.duckdns.ibooku.dto.response.library.LoanStatus;
import org.duckdns.ibooku.entity.library.Library;
import org.duckdns.ibooku.repository.LibraryRepository;
import org.duckdns.ibooku.util.JSONUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class LibraryService {
    private static final int LOAN_STATUS_CONCURRENCY = 8; // 정보나루에 한꺼번에 보내는 요청 수
    private static final Duration LOAN_STATUS_TIMEOUT = Duration.ofSeconds(15);

    private final LibraryBigdataClient libraryBigdataClient;
    private final LibraryRepository libraryRepository;

    /** 가까운 순서로 돌려준다. 대출 가능 여부를 확인하지 못한 도서관도 빼지 않고 UNKNOWN으로 표시한다. */
    public List<LibraryResponseDTO> list(String isbn, double lat, double lon) {
        List<Library> libraries = libraryRepository.findByLatLonRange(lat, lon);
        List<LoanStatus> loanStatuses = loanStatuses(isbn, libraries);

        return IntStream.range(0, libraries.size())
                .mapToObj(i -> toResponse(libraries.get(i), loanStatuses.get(i), distance(lat, lon, libraries.get(i))))
                .sorted(Comparator.comparingDouble(LibraryResponseDTO::distance))
                .toList();
    }

    private LibraryResponseDTO toResponse(Library library, LoanStatus loanStatus, double distance) {
        return LibraryResponseDTO.builder()
                .id(library.getId())
                .name(library.getName())
                .address(library.getAddress())
                .libCode(library.getLibCode())
                .content(library.getContent())
                .telephone(library.getTelephone())
                .website(library.getWebsite())
                .lat(library.getLat())
                .lon(library.getLon())
                .bookExist(loanStatus == LoanStatus.AVAILABLE)
                .loanStatus(loanStatus)
                .distance(distance)
                .build();
    }

    /** 응답이 없는 도서관 때문에 전체가 늦어지지 않도록 동시에 조회하고, 제한 시간이 지나면 나머지는 UNKNOWN으로 둔다. */
    private List<LoanStatus> loanStatuses(String isbn, List<Library> libraries) {
        List<Callable<LoanStatus>> tasks = libraries.stream()
                .<Callable<LoanStatus>>map(library -> () -> loanStatus(isbn, library.getLibCode()))
                .toList();

        try (ExecutorService executor = Executors.newFixedThreadPool(LOAN_STATUS_CONCURRENCY, Thread.ofVirtual().factory())) {
            return executor.invokeAll(tasks, LOAN_STATUS_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS).stream()
                    .map(task -> task.state() == Future.State.SUCCESS ? task.resultNow() : LoanStatus.UNKNOWN)
                    .toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExternalApiException("대출 가능 여부 조회가 중단됐습니다.");
        }
    }

    private LoanStatus loanStatus(String isbn, String libCode) {
        // 정보나루가 모르는 도서관이나 ISBN이면 result 없이 응답한다.
        if (libraryBigdataClient.bookExist(libCode, isbn).get("result") instanceof JsonObject result) {
            return switch (JSONUtils.getString(result, "loanAvailable")) {
                case "Y" -> LoanStatus.AVAILABLE;
                case "N" -> LoanStatus.NOT_AVAILABLE;
                default -> LoanStatus.UNKNOWN;
            };
        }
        log.warn("도서 소장 여부를 확인할 수 없습니다. libCode: {}", libCode);
        return LoanStatus.UNKNOWN;
    }

    private double distance(double lat, double lon, Library library) {
        double theta = lon - library.getLon();
        double dist = Math.sin(deg2rad(lat)) * Math.sin(deg2rad(library.getLat())) + Math.cos(deg2rad(lat)) * Math.cos(deg2rad(library.getLat())) * Math.cos(deg2rad(theta));

        dist = Math.acos(Math.min(1.0, dist)); // 같은 위치에서 부동소수점 오차로 NaN이 되는 것을 막는다.
        dist = rad2deg(dist);
        dist = dist * 60 * 1.1515;

        return dist * 1609.344;
    }

    private static double deg2rad(double deg) {
        return (deg * Math.PI / 180.0);
    }

    private static double rad2deg(double rad) {
        return (rad * 180 / Math.PI);
    }

    public String insert() {
        int num = 1;

        for (int page = 1; page <= 146; page++) {
            JsonObject response = libraryBigdataClient.libraries(page);
            JsonArray libs = response.getAsJsonArray("libs");

            for (Object o: libs) {
                JsonObject obj = (JsonObject) o;
                JsonObject lib = obj.getAsJsonObject("lib");

                String name = lib.get("libName").getAsString();
                String libCode = lib.get("libCode").getAsString();
                String address = lib.get("address").getAsString();
                String content = JSONUtils.getString(lib, "operatingTime");
                String telephone = lib.get("tel").getAsString();
                String website = lib.get("homepage").getAsString();
                Double lat = Double.parseDouble(lib.get("latitude").getAsString());
                Double lon = Double.parseDouble(lib.get("longitude").getAsString());

                Library library = Library.builder()
                        .name(name)
                        .libCode(libCode)
                        .address(address)
                        .content(content)
                        .telephone(telephone)
                        .website(website)
                        .lat(lat)
                        .lon(lon)
                        .build();

                libraryRepository.save(library);

                log.info("{}/1458 -> 남은개수 : {}", num, 1458 - num);
                num++;
            }
        }

        return "success";
    }
}
