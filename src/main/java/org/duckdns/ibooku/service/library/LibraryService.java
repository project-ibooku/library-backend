package org.duckdns.ibooku.service.library;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.duckdns.ibooku.client.LibraryBigdataClient;
import org.duckdns.ibooku.dto.response.library.LibraryResponseDTO;
import org.duckdns.ibooku.entity.library.Library;
import org.duckdns.ibooku.repository.LibraryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class LibraryService {
    private final LibraryBigdataClient libraryBigdataClient;
    private final LibraryRepository libraryRepository;

    public List<LibraryResponseDTO> list(String isbn, double lat, double lon) {
        return libraryRepository.findByLatLonRange(lat, lon).stream()
                .map(library -> {
                    boolean isBookExist = isBookExist(isbn, library.getLibCode());
                    double distance = distance(lat, lon, library);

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
                            .isBookExist(isBookExist)
                            .distance(distance)
                            .build();
                    }
                )
                .collect(Collectors.toList());
    }

    private boolean isBookExist(String isbn, String libCode) {


        try {

            JsonObject response = libraryBigdataClient.bookExist(libCode, isbn);
            JsonObject result = response.getAsJsonObject("result");

            return result.get("loanAvailable").getAsString().equals("Y") ? true : false;
        } catch(Exception e) {
            e.printStackTrace();
            log.error("통신 오류가 발생했습니다.");
            throw new RuntimeException();
        }
    }

    private double distance(double lat, double lon, Library library) {
        double theta = lon - library.getLon();
        double dist = Math.sin(deg2rad(lat)) * Math.sin(deg2rad(library.getLat())) + Math.cos(deg2rad(lat)) * Math.cos(deg2rad(library.getLat())) * Math.cos(deg2rad(theta));

        dist = Math.acos(dist);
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


            try {

                JsonObject response = libraryBigdataClient.libraries(page);
                JsonArray libs = response.getAsJsonArray("libs");


                for (Object o: libs) {
                    JsonObject obj = (JsonObject) o;
                    JsonObject lib = obj.getAsJsonObject("lib");

                    String name = lib.get("libName").getAsString();
                    String libCode = lib.get("libCode").getAsString();
                    String address = lib.get("address").getAsString();
                    String content = lib.get("operatingTime") == null ? null : lib.get("operatingTime").getAsString();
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

                    System.out.println(num + "/1458 -> 남은개수 : " + (1458-num));
                    num++;
                }
            } catch(Exception e) {
                e.printStackTrace();
                log.error("통신 오류가 발생했습니다.");
                throw new RuntimeException();
            }
        }

        return "success";
    }
}
