package org.duckdns.ibooku;

import com.sun.net.httpserver.HttpServer;
import jakarta.mail.internet.MimeMessage;
import org.duckdns.ibooku.entity.library.Library;
import org.duckdns.ibooku.entity.review.Review;
import org.duckdns.ibooku.entity.user.User;
import org.duckdns.ibooku.repository.EmailRepository;
import org.duckdns.ibooku.repository.LibraryRepository;
import org.duckdns.ibooku.repository.ReviewRepository;
import org.duckdns.ibooku.repository.UserRepository;
import org.duckdns.ibooku.service.user.AccessTokenService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.atLeastOnce;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 앱이 쓰는 API를 메모리 DB와 모의 외부 API로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class ApiTests {
    private static final String ISBN = "9788936434267";
    private static final String BOOK = """
            {"titleInfo": "책", "isbn": "9788936434267 9788936434268", "imageUrl": "kolis_on/a.jpg",
             "kdcName1s": "문학", "authorInfo": "저자", "pubInfo": null}""";
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    /** 경로별 모의 응답. 등록하지 않은 경로는 500으로 응답한다. */
    private static final Map<String, String> RESPONSES = new ConcurrentHashMap<>();
    private static final Map<String, String> QUERIES = new ConcurrentHashMap<>();
    private static final Map<String, String> BODIES = new ConcurrentHashMap<>();
    private static final Map<String, String> HEADERS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> CALLS = new ConcurrentHashMap<>();
    /** 이 도서관의 대출 가능 여부 조회만 500으로 응답한다. */
    private static volatile String failingLibCode;
    private static HttpServer externalApi;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private LibraryRepository libraryRepository;
    @Autowired
    private EmailRepository emailRepository;
    @Autowired
    private AccessTokenService accessTokenService;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @MockitoBean
    private JavaMailSender javaMailSender;

    private String email;

    @BeforeAll
    static void startExternalApi() throws Exception {
        if (externalApi != null) {
            return;
        }
        externalApi = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        externalApi.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            QUERIES.put(path, String.valueOf(exchange.getRequestURI().getRawQuery()));
            BODIES.put(path, new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            HEADERS.put(path, String.valueOf(exchange.getRequestHeaders().getFirst("appKey")));
            CALLS.merge(path, 1, Integer::sum);
            String body = String.valueOf(exchange.getRequestURI().getRawQuery()).contains("libCode=" + failingLibCode + "&") ? null : RESPONSES.get(path);
            byte[] bytes = (body == null ? "error" : body).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(body == null ? 500 : 200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        externalApi.start();
    }

    @AfterAll
    static void stopExternalApi() {
        externalApi.stop(0);
    }

    @DynamicPropertySource
    static void externalApiUrl(DynamicPropertyRegistry registry) throws Exception {
        startExternalApi();
        String url = "http://localhost:" + externalApi.getAddress().getPort();
        registry.add("api-url.nl", () -> url);
        registry.add("api-url.library-bigdata", () -> url);
        registry.add("api-url.tmap", () -> url);
    }

    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        libraryRepository.deleteAll();
        userRepository.deleteAll();
        CALLS.clear();
        failingLibCode = null;
        RESPONSES.clear();
        RESPONSES.put("/NL/search/openApi/search.do", "{\"result\": [" + BOOK + "]}");
        RESPONSES.put("/api/srchDtlList", "{\"response\": {\"detail\": [{\"book\": {\"bookImageURL\": \"https://image\", \"description\": \"설명\"}}]}}");
        email = "tester" + SEQUENCE.incrementAndGet() + "@example.com";
        given(javaMailSender.createMimeMessage()).willAnswer(invocation -> new JavaMailSenderImpl().createMimeMessage());
    }

    // 회원가입과 로그인

    @Test
    void 이메일을_인증해야_가입할_수_있다() throws Exception {
        join(email, "테스터").andExpect(status().isForbidden());

        String code = sendCode();
        validate("wrong1").andExpect(content().string("false"));
        join(email, "테스터").andExpect(status().isForbidden());

        validate(code).andExpect(content().string("true"));
        validate(code).andExpect(content().string("true"));
        join(email, "테스터").andExpect(content().string("true"));

        User user = userRepository.findFirstByEmailOrderByIdAsc(email);
        assertThat(user.getPassword()).startsWith("$2").doesNotContain("Demo1234!");

        login("Demo1234!").andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.nickname").value("테스터"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(86400));
        login("wrong").andExpect(status().isUnauthorized());
    }

    @Test
    void 인증_기록은_한_번만_쓰고_이미_있는_이메일과_닉네임은_거절한다() throws Exception {
        validate(sendCode());
        join(email, "하나").andExpect(content().string("true"));
        join(email, "둘").andExpect(status().isConflict());

        userRepository.deleteAll();
        join(email, "하나").andExpect(status().isForbidden());

        saveUser("other@example.com", "하나");
        validate(sendCode());
        join(email, "하나").andExpect(status().isConflict());
    }

    @Test
    void 인증_코드를_여러_번_틀리면_맞는_코드도_거절한다() throws Exception {
        String code = sendCode();
        for (int i = 0; i < 5; i++) {
            validate("wrong1").andExpect(content().string("false"));
        }
        validate(code).andExpect(status().isTooManyRequests());

        validate(sendCode()).andExpect(content().string("true"));
    }

    @Test
    void 인증_메일과_로그인_시도_횟수를_제한한다() throws Exception {
        for (int i = 0; i < 5; i++) {
            sendCode();
        }
        postJson("/user/send-email", "{\"email\": \"" + email + "\"}").andExpect(status().isTooManyRequests());

        for (int i = 0; i < 10; i++) {
            login("wrong").andExpect(status().isUnauthorized());
        }
        login("wrong").andExpect(status().isTooManyRequests());
    }

    @Test
    void 메일_발송에_실패하면_502이고_이메일과_코드를_로그에_남기지_않는다(CapturedOutput output) throws Exception {
        long before = emailRepository.count();
        willThrow(new MailSendException("failed: " + email)).given(javaMailSender).send(any(MimeMessage.class));

        postJson("/user/send-email", "{\"email\": \"" + email + "\"}").andExpect(status().isBadGateway());

        assertThat(emailRepository.count()).isEqualTo(before);
        assertThat(output.getAll()).doesNotContain(email);
    }

    @Test
    void 잘못된_입력은_400이다() throws Exception {
        for (String body : new String[]{"{}", "{\"email\": \"abc\"}", "{\"email\":"}) {
            postJson("/user/send-email", body).andExpect(status().isBadRequest());
        }
        postJson("/user/login", "{}").andExpect(status().isBadRequest());
        postJson("/user/join", "{\"email\": \"a@example.com\", \"password\": \"Demo1234!\", \"gender\": \"MALE\", \"birth\": \"19990101\", \"nickname\": \"a\"}")
                .andExpect(status().isBadRequest());
        postJson("/user/join", "{\"email\": \"a@example.com\", \"password\": \"" + "가".repeat(30) + "\", \"gender\": \"M\", \"birth\": \"19990101\", \"nickname\": \"a\"}")
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/library/list").param("isbn", ISBN).param("lat", "NaN").param("lon", "0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/review/place").param("email", "").param("lat", "91").param("lon", "0")).andExpect(status().isBadRequest());
    }

    @Test
    void 생년월일은_실제로_있는_지난_날짜만_받는다() throws Exception {
        String tomorrow = LocalDate.now(ZoneId.of("Asia/Seoul")).plusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE);
        for (String birth : new String[]{"20230229", "19991301", "00000000", "99999999", "1999-1-1", tomorrow}) {
            joinWithBirth(birth).andExpect(status().isBadRequest());
        }
        // 입력 검증을 통과하면 이메일 미인증(403)으로 응답한다.
        for (String birth : new String[]{"20240229", "19990101", LocalDate.now(ZoneId.of("Asia/Seoul")).format(DateTimeFormatter.BASIC_ISO_DATE)}) {
            joinWithBirth(birth).andExpect(status().isForbidden());
        }
    }

    @Test
    void 평점이_없거나_정렬_순서를_모르거나_닉네임이_길면_400이다() throws Exception {
        saveUser(email, "작성자");
        for (String point : new String[]{"", ", \"point\": null", ", \"point\": -0.1", ", \"point\": \"NaN\""}) {
            mockMvc.perform(post("/review/write").header("Authorization", token()).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"isbn\": \"" + ISBN + "\", \"content\": \"\"" + point + "}")).andExpect(status().isBadRequest());
        }
        for (String sortType : new String[]{"NEW", "ASC", "DESC", "new"}) {
            list(sortType, false);
        }
        for (String sortType : new String[]{"old", ""}) {
            mockMvc.perform(get("/review/list").param("isbn", ISBN).param("isSpoilerNone", "false").param("sortType", sortType)).andExpect(status().isBadRequest());
        }
        mockMvc.perform(get("/user/nickname-check").param("nickname", "가".repeat(20))).andExpect(status().isOk());
        mockMvc.perform(get("/user/nickname-check").param("nickname", "가".repeat(21))).andExpect(status().isBadRequest());
    }

    private ResultActions joinWithBirth(String birth) throws Exception {
        return postJson("/user/join", "{\"email\": \"" + email + "\", \"password\": \"Demo1234!\", \"gender\": \"M\", \"birth\": \"" + birth + "\", \"nickname\": \"새이름\"}");
    }

    @Test
    void 검증에_실패한_비밀번호를_로그에_남기지_않는다(CapturedOutput output) throws Exception {
        postJson("/user/join", "{\"email\": \"a@example.com\", \"password\": \"s3cret!\", \"gender\": \"M\", \"birth\": \"19990101\", \"nickname\": \"a\"}")
                .andExpect(status().isBadRequest());
        assertThat(output.getAll()).doesNotContain("s3cret!");
    }

    // 리뷰

    @Test
    void 리뷰를_쓰고_정렬과_스포일러_조건으로_조회한다() throws Exception {
        saveUser(email, "작성자");
        write(email, 4.5, false).andExpect(content().string("true"));
        write(email, 2, true).andExpect(content().string("true"));
        write(email, 5.1, false).andExpect(status().isBadRequest());
        write("nobody@example.com", 3, false).andExpect(status().isForbidden());
        write("", 3, false).andExpect(status().isOk());
        reviewRepository.delete(reviewRepository.findReviewsByIsbnOrderByIdDesc(ISBN).getFirst());

        list("asc", false).andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].point").value(2.0));
        list("desc", false).andExpect(jsonPath("$[0].point").value(4.5));
        list("new", false).andExpect(jsonPath("$[0].spoiler").value(true));
        list("new", true).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].writer").value(true))
                .andExpect(jsonPath("$[0].email").value("te***@example.com"))
                .andExpect(jsonPath("$[0].nickname").value("작성자"));
    }

    @Test
    void 도서별_리뷰에도_도서와_위치를_담고_도서_조회에_실패해도_응답한다() throws Exception {
        User user = saveUser(email, "작성자");
        reviewRepository.save(Review.builder().user(user).isbn(ISBN).content("").lat(37.5).lon(127.0).point(3).build());
        int withoutDate = reviewRepository.save(Review.builder().user(user).isbn(ISBN).content("").point(2).build()).getId();
        jdbcTemplate.update("UPDATE review SET created_at = NULL WHERE id = ?", withoutDate);

        list("new", false).andExpect(jsonPath("$[0].createdAt").value(nullValue()))
                .andExpect(jsonPath("$[0].lat").value(nullValue()))
                .andExpect(jsonPath("$[1].createdAt").isNotEmpty())
                .andExpect(jsonPath("$[1].lat").value(37.5))
                .andExpect(jsonPath("$[1].lon").value(127.0))
                .andExpect(jsonPath("$[1].bookName").value("책"))
                .andExpect(jsonPath("$[1].bookAuthor").value("저자"));
        assertThat(CALLS.get("/NL/search/openApi/search.do")).isEqualTo(1);

        RESPONSES.clear();
        list("new", false).andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[1].bookName").value(""));
    }

    @Test
    void 도서_조회에_실패해도_주변_리뷰를_보여준다() throws Exception {
        User user = saveUser(email, "작성자");
        reviewRepository.save(Review.builder().user(user).isbn(ISBN).content("").lat(37.5).lon(127.0).point(3).build());

        place().andExpect(jsonPath("$[0].bookName").value("책")).andExpect(jsonPath("$[0].bookAuthor").value("저자"));

        RESPONSES.put("/NL/search/openApi/search.do", "{\"result\": []}");
        place().andExpect(jsonPath("$[0].bookName").value(""));

        RESPONSES.clear();
        place().andExpect(status().isOk()).andExpect(jsonPath("$[0].bookName").value("")).andExpect(jsonPath("$[0].id").isNumber());
    }

    @Test
    void 리뷰_작성은_로그인한_사용자만_할_수_있다() throws Exception {
        saveUser(email, "작성자");
        User deleted = saveUser("deleted@example.com", "탈퇴");
        String deletedToken = "Bearer " + accessTokenService.issue(deleted.getId());
        userRepository.delete(deleted);

        String body = "{\"email\": \"" + email + "\", \"isbn\": \"" + ISBN + "\", \"content\": \"\", \"point\": 3}";
        postJson("/review/write", body).andExpect(status().isUnauthorized()).andExpect(header().string("WWW-Authenticate", "Bearer"));
        for (String token : new String[]{"Bearer wrong", "Bearer ", token() + "x", "Basic abc", unsigned(token()), deletedToken}) {
            mockMvc.perform(post("/review/write").header("Authorization", token).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized());
        }
        assertThat(reviewRepository.count()).isZero();
    }

    @Test
    void 리뷰_조회는_토큰이_없거나_잘못돼도_되고_writer는_토큰으로만_정한다() throws Exception {
        User user = saveUser(email, "작성자");
        reviewRepository.save(Review.builder().user(user).isbn(ISBN).content("").lat(37.5).lon(127.0).point(3).build());

        for (String path : new String[]{"/review/list?isSpoilerNone=false&sortType=new&isbn=" + ISBN, "/review/place?lat=37.5&lon=127.0"}) {
            mockMvc.perform(get(path).param("email", email)).andExpect(status().isOk()).andExpect(jsonPath("$[0].writer").value(false));
            mockMvc.perform(get(path).header("Authorization", "Bearer wrong")).andExpect(status().isOk()).andExpect(jsonPath("$[0].writer").value(false));
            mockMvc.perform(get(path).header("Authorization", token())).andExpect(status().isOk()).andExpect(jsonPath("$[0].writer").value(true));
        }
        // 만료된 토큰을 함께 보내도 로그인할 수 있어야 한다.
        mockMvc.perform(get("/user/email-check").param("email", email).header("Authorization", "Bearer wrong")).andExpect(status().isOk());
    }

    /** 서명 알고리즘을 none으로 바꾼 토큰 */
    private static String unsigned(String token) {
        String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        return "Bearer " + header + "." + token.split("\\.")[1] + ".";
    }

    // 도서와 도서관

    @Test
    void 도서를_검색하고_검색어를_인코딩한다() throws Exception {
        mockMvc.perform(get("/book/search").param("keyword", "a&key=b"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("책"))
                .andExpect(jsonPath("$[0].isbn").value(ISBN))
                .andExpect(jsonPath("$[0].image").value("https://image"))
                .andExpect(jsonPath("$[0].content").value("설명"))
                .andExpect(jsonPath("$[0].publisher").value(""));
        assertThat(QUERIES.get("/NL/search/openApi/search.do")).endsWith("&kwd=a%26key%3Db");
    }

    @Test
    void 상세_조회가_실패하면_기본_정보로_응답한다() throws Exception {
        RESPONSES.remove("/api/srchDtlList");

        mockMvc.perform(get("/book/info").param("isbn", ISBN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.image").value("http://cover.nl.go.kr/kolis_on/a.jpg"))
                .andExpect(jsonPath("$.content").value(""));
        mockMvc.perform(get("/book/search").param("keyword", "책")).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void 없는_도서는_404이고_외부_API_장애는_502이며_인증키를_남기지_않는다(CapturedOutput output) throws Exception {
        RESPONSES.put("/NL/search/openApi/search.do", "{\"result\": []}");
        mockMvc.perform(get("/book/info").param("isbn", ISBN)).andExpect(status().isNotFound());

        for (String body : new String[]{"<html>", "{}", "[]", ""}) {
            RESPONSES.put("/NL/search/openApi/search.do", body);
            mockMvc.perform(get("/book/search").param("keyword", "책")).andExpect(status().isBadGateway());
        }
        RESPONSES.clear();
        mockMvc.perform(get("/book/search").param("keyword", "책")).andExpect(status().isBadGateway());
        assertThat(output.getAll()).contains("외부 API 호출 실패").doesNotContain("test-key");
    }

    @Test
    void 주변_도서관과_대출_가능_여부를_조회한다() throws Exception {
        libraryRepository.save(library("가까운 도서관", 37.5));
        libraryRepository.save(library("먼 도서관", 35.0));
        RESPONSES.put("/api/bookExist", "{\"response\": {\"result\": {\"hasBook\": \"Y\", \"loanAvailable\": \"Y\"}}}");

        libraries().andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("가까운 도서관"))
                .andExpect(jsonPath("$[0].bookExist").value(true))
                .andExpect(jsonPath("$[0].loanStatus").value("AVAILABLE"))
                .andExpect(jsonPath("$[0].distance").value(0.0));

        RESPONSES.put("/api/bookExist", "{\"response\": {\"error\": \"unknown\"}}");
        libraries().andExpect(jsonPath("$[0].bookExist").value(false)).andExpect(jsonPath("$[0].loanStatus").value("UNKNOWN"));

        RESPONSES.put("/api/bookExist", "{\"response\": {\"result\": {\"hasBook\": \"Y\", \"loanAvailable\": \"N\"}}}");
        libraries().andExpect(jsonPath("$[0].bookExist").value(false)).andExpect(jsonPath("$[0].loanStatus").value("NOT_AVAILABLE"));
    }

    @Test
    void 일부_도서관의_조회가_실패해도_모두_거리순으로_응답한다() throws Exception {
        libraryRepository.save(library("먼 곳", "1", 37.53));
        libraryRepository.save(library("실패", "2", 37.51));
        libraryRepository.save(library("가까운 곳", "3", 37.5));
        RESPONSES.put("/api/bookExist", "{\"response\": {\"result\": {\"hasBook\": \"Y\", \"loanAvailable\": \"Y\"}}}");
        failingLibCode = "2";

        libraries().andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(contains("가까운 곳", "실패", "먼 곳")))
                .andExpect(jsonPath("$[*].loanStatus").value(contains("AVAILABLE", "UNKNOWN", "AVAILABLE")))
                .andExpect(jsonPath("$[*].bookExist").value(contains(true, false, true)));

        RESPONSES.clear();
        libraries().andExpect(status().isOk()).andExpect(jsonPath("$[*].loanStatus").value(contains("UNKNOWN", "UNKNOWN", "UNKNOWN")));
    }

    @Test
    void 다른_출처의_웹_요청은_허용하지_않는다() throws Exception {
        mockMvc.perform(get("/user/email-check").param("email", email).header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // 외부 API 중계

    @Test
    void 연관_검색어를_외부_API의_구조_그대로_전달한다(CapturedOutput output) throws Exception {
        RESPONSES.put("/NL/search/openApi/search.do", "{\"total\": 1, \"kwd\": \"test-key\", \"result\": [{\"titleInfo\": \"역사\", \"licYn\": null}]}");
        keywords("역사&key=x", "10.0.0.1").andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"total\": 1, \"kwd\": \"\", \"result\": [{\"titleInfo\": \"역사\", \"licYn\": null}]}"));
        assertThat(QUERIES.get("/NL/search/openApi/search.do"))
                .contains("key=test-key&", "kwd=%EC%97%AD%EC%82%AC%26key%3Dx&", "srchTarget=title", "pageSize=10", "apiType=json");

        RESPONSES.put("/NL/search/openApi/search.do", "{\"total\": 0, \"result\": null}");
        keywords("없는책", "10.0.0.1").andExpect(status().isOk());
        for (String body : new String[]{"{\"error\": \"인증키 오류\"}", "<html>"}) {
            RESPONSES.put("/NL/search/openApi/search.do", body);
            keywords("비밀검색어", "10.0.0.1").andExpect(status().isBadGateway()).andExpect(jsonPath("$.status").doesNotExist());
        }
        for (String keyword : new String[]{"", " ", "가".repeat(101), "a\nb"}) {
            keywords(keyword, "10.0.0.1").andExpect(status().isBadRequest());
        }
        assertThat(output.getAll()).doesNotContain("비밀검색어", "test-key");
    }

    @Test
    void 인기_도서는_기간을_검증하고_잠시_캐시한다() throws Exception {
        String body = "{\"response\": {\"resultNum\": 1, \"docs\": [{\"doc\": {\"no\": 1, \"bookname\": \"책\"}}]}}";
        RESPONSES.put("/api/loanItemSrch", body);
        popularBooks("2024-07-01", "2024-07-31", "10.0.1.1").andExpect(status().isOk()).andExpect(content().json(body));
        popularBooks("2024-07-01", "2024-07-31", "10.0.1.1").andExpect(status().isOk()).andExpect(content().json(body));
        assertThat(CALLS.get("/api/loanItemSrch")).isEqualTo(1);
        assertThat(QUERIES.get("/api/loanItemSrch")).isEqualTo("authKey=test-key&startDt=2024-07-01&endDt=2024-07-31&pageSize=10&format=json");

        for (String[] period : new String[][]{{"2024-08-01", "2024-07-31"}, {"2023-01-01", "2024-07-31"}, {"1999-12-31", "2000-01-01"},
                {"2024-02-30", "2024-03-01"}, {"20240701", "20240731"}, {"2999-01-01", "2999-01-02"}, {"2024-07-01", ""}}) {
            popularBooks(period[0], period[1], "10.0.1.1").andExpect(status().isBadRequest());
        }

        // 인증키 오류처럼 200으로 오는 오류는 캐시하지 않는다.
        RESPONSES.put("/api/loanItemSrch", "{\"response\": {\"error\": \"인증키 오류\"}}");
        popularBooks("2024-06-01", "2024-06-30", "10.0.1.1").andExpect(status().isBadGateway());
        RESPONSES.put("/api/loanItemSrch", body);
        popularBooks("2024-06-01", "2024-06-30", "10.0.1.1").andExpect(status().isOk());
    }

    @Test
    void 도보_경로는_검증한_필드만_전달한다(CapturedOutput output) throws Exception {
        String body = "{\"type\": \"FeatureCollection\", \"features\": [{\"geometry\": {\"type\": \"Point\", \"coordinates\": [126.978, 37.5665]}}]}";
        RESPONSES.put("/tmap/routes/pedestrian", body);
        route("37.123456", "\"출발\", \"searchOption\": 30", "10.0.2.1").andExpect(status().isOk()).andExpect(content().json(body));
        assertThat(HEADERS.get("/tmap/routes/pedestrian")).isEqualTo("test-key");
        assertThat(BODIES.get("/tmap/routes/pedestrian"))
                .isEqualTo("{\"startX\":126.978,\"startY\":37.123456,\"endX\":126.99,\"endY\":37.58,\"startName\":\"출발\",\"endName\":\"도착\"}");

        for (String startY : new String[]{"null", "91", "0", "\"NaN\"", "\"abc\""}) {
            route(startY, "\"출발\"", "10.0.2.1").andExpect(status().isBadRequest());
        }
        route("37.5", "\"\"", "10.0.2.1").andExpect(status().isBadRequest());

        RESPONSES.clear();
        route("37.123456", "\"비밀출발지\"", "10.0.2.1").andExpect(status().isBadGateway());
        assertThat(output.getAll()).doesNotContain("37.123456", "비밀출발지", "test-key");
    }

    @Test
    void IP별_한도는_헤더로_피할_수_없다() throws Exception {
        RESPONSES.put("/tmap/routes/pedestrian", "{\"features\": []}");
        for (int i = 0; i < 10; i++) {
            route("37.5", "\"출발\"", "10.0.3.1").andExpect(status().isOk());
        }
        route("37.5", "\"출발\"", "10.0.3.1").andExpect(status().isTooManyRequests());
        route("37.5", "\"출발\"", "10.0.3.2").andExpect(status().isOk());
    }

    private ResultActions keywords(String keyword, String address) throws Exception {
        return mockMvc.perform(get("/external/keywords").param("keyword", keyword).with(from(address)));
    }

    private ResultActions popularBooks(String startDt, String endDt, String address) throws Exception {
        return mockMvc.perform(get("/external/popular-books").param("startDt", startDt).param("endDt", endDt).with(from(address)));
    }

    private ResultActions route(String startY, String startName, String address) throws Exception {
        return mockMvc.perform(post("/external/pedestrian-route").with(from(address)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"startX\": 126.978, \"startY\": " + startY + ", \"endX\": 126.99, \"endY\": 37.58, \"startName\": " + startName + ", \"endName\": \"도착\"}"));
    }

    /** 요청마다 다른 X-Forwarded-For를 붙여도 접속 주소로 센다. */
    private static RequestPostProcessor from(String address) {
        return request -> {
            request.setRemoteAddr(address);
            request.addHeader("X-Forwarded-For", "203.0.113." + SEQUENCE.incrementAndGet());
            return request;
        };
    }

    private String sendCode() throws Exception {
        postJson("/user/send-email", "{\"email\": \"" + email + "\"}").andExpect(content().string("true"));

        ArgumentCaptor<MimeMessage> message = ArgumentCaptor.forClass(MimeMessage.class);
        then(javaMailSender).should(atLeastOnce()).send(message.capture());
        Matcher matcher = Pattern.compile("\\[([a-z0-9]{6})]").matcher((String) message.getValue().getContent());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    private ResultActions validate(String code) throws Exception {
        return postJson("/user/validate-email", "{\"email\": \"" + email + "\", \"code\": \"" + code + "\"}");
    }

    private ResultActions join(String email, String nickname) throws Exception {
        return postJson("/user/join", "{\"email\": \"" + email + "\", \"password\": \"Demo1234!\", \"gender\": \"M\", \"birth\": \"19990101\", \"nickname\": \"" + nickname + "\"}");
    }

    private ResultActions login(String password) throws Exception {
        return postJson("/user/login", "{\"email\": \"" + email + "\", \"password\": \"" + password + "\"}");
    }

    private String token() {
        return "Bearer " + accessTokenService.issue(userRepository.findFirstByEmailOrderByIdAsc(email).getId());
    }

    private ResultActions write(String email, double point, boolean spoiler) throws Exception {
        return mockMvc.perform(post("/review/write").header("Authorization", token()).contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"" + email + "\", \"isbn\": \"" + ISBN + "\", \"content\": \"\", \"point\": " + point + ", \"lat\": null, \"lon\": null, \"spoiler\": " + spoiler + "}"));
    }

    private ResultActions list(String sortType, boolean isSpoilerNone) throws Exception {
        return mockMvc.perform(get("/review/list").header("Authorization", token()).param("isbn", ISBN)
                .param("isSpoilerNone", String.valueOf(isSpoilerNone)).param("sortType", sortType)).andExpect(status().isOk());
    }

    private ResultActions place() throws Exception {
        return mockMvc.perform(get("/review/place").param("email", email).param("lat", "37.5").param("lon", "127.0"));
    }

    private ResultActions libraries() throws Exception {
        return mockMvc.perform(get("/library/list").param("isbn", ISBN).param("lat", "37.5").param("lon", "127.0"));
    }

    private ResultActions postJson(String path, String body) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private User saveUser(String email, String nickname) {
        return userRepository.save(User.builder().email(email).password("x").gender("M").birth("19990101").nickname(nickname).build());
    }

    private Library library(String name, double lat) {
        return library(name, "1", lat);
    }

    private Library library(String name, String libCode, double lat) {
        return Library.builder().name(name).libCode(libCode).address("").content("").telephone("").website("").lat(lat).lon(127.0).build();
    }
}
