# library-backend

I Book U(아이북유)의 백엔드 API 서버입니다. 도서를 검색하고, 리뷰를 위치와 함께 남기고, 주변 도서관에서 책을 빌릴 수 있는지 확인하는 Android 앱에 데이터를 제공합니다.

## 구성

```mermaid
flowchart LR
    app[Android 앱] -->|HTTPS 8080| api[Spring Boot API]
    api --> db[(MariaDB)]
    api --> nl[국립중앙도서관 Open API]
    api --> bigdata[도서관 정보나루 Open API]
    api --> tmap[TMAP Open API]
    api --> smtp[메일 서버]
```

| 경로 | 내용 |
|---|---|
| `src/main/java/org/duckdns/ibooku/controller` | API 엔드포인트. 주소, 요청 값, Swagger 문서는 `api` 패키지의 인터페이스에 정의 |
| `src/main/java/org/duckdns/ibooku/service` | 도서, 도서관, 리뷰, 사용자 기능 |
| `src/main/java/org/duckdns/ibooku/client` | 외부 도서 API 호출 |
| `src/main/java/org/duckdns/ibooku/repository`, `entity` | DB 조회와 테이블 매핑 |
| `docker/mariadb/init` | 로컬 DB 스키마와 데모 데이터 |
| `.github/workflows/deploy-api.yml` | 빌드와 테스트, 이미지 게시와 배포(지금은 꺼 둠) |

## 기능

- **도서**: 국립중앙도서관에서 도서를 검색하고, 도서관 정보나루에서 표지와 소개를 가져와 평균 평점과 함께 보여줍니다.
- **도서관**: 현재 위치에서 위도와 경도가 각각 0.05도(약 5km) 안에 있는 도서관을 가까운 순서로 보여주고 대출 가능 여부를 알려줍니다.
- **리뷰**: 평점, 스포일러 여부, 위치를 담아 리뷰를 쓰고 도서별 또는 주변 위치별로 조회합니다.
- **외부 API 중계**: 앱에 인증키를 넣지 않도록 연관 검색어, 인기 도서, 도보 경로를 서버가 대신 조회합니다.
- **회원**: 이메일 인증 코드를 확인한 뒤 가입하고 로그인합니다.

## API 목록

서버를 띄운 뒤 `/swagger-ui/index.html`에서 요청과 응답 형식, 오류, 예시를 확인하고 직접 호출해 볼 수 있습니다. OpenAPI 문서는 `/v3/api-docs`에 있습니다. 둘 다 누구나 볼 수 있으며, 공개하지 않으려면 환경변수 `SWAGGER_ENABLED=false`로 끕니다.

![로컬에서 실행한 Swagger 화면](docs/images/swagger.png)

| 메서드 | 경로 | 설명 | 요청 값 |
|---|---|---|---|
| GET | `/book/search` | 도서 검색 | `keyword` |
| GET | `/book/info` | ISBN으로 도서 조회. 없으면 404 | `isbn` |
| GET | `/library/list` | 주변 도서관과 대출 가능 여부(`loanStatus`: `AVAILABLE`, `NOT_AVAILABLE`, 확인하지 못하면 `UNKNOWN`) | `isbn`, `lat`, `lon` |
| GET | `/review/list` | 도서별 리뷰 | `isbn`, `isSpoilerNone`, `sortType`(`NEW`, `ASC`, `DESC`, 대소문자 구분 없음) |
| GET | `/review/place` | 주변 리뷰 | `lat`, `lon` |
| POST | `/review/write` | 리뷰 작성. 로그인 필요 | `isbn`, `content`, `point`(0~5), `spoiler`, `lat`, `lon` |
| POST | `/user/send-email` | 인증 코드 발송 | `email` |
| POST | `/user/validate-email` | 인증 코드 확인. 코드는 5분 동안 유효 | `email`, `code` |
| POST | `/user/join` | 가입. 코드 확인 후 30분 안에 요청 | `email`, `password`, `gender`(`M`, `F`), `birth`(`yyyyMMdd`, 실제로 있는 지난 날짜), `nickname` |
| POST | `/user/login` | 로그인. 성공하면 24시간 동안 쓰는 `accessToken`을 발급 | `email`, `password` |
| GET | `/user/email-check` | 가입된 이메일이면 `true` | `email` |
| GET | `/user/nickname-check` | 사용 중인 닉네임이면 `true` | `nickname`(20자 이하) |
| GET | `/external/keywords` | 연관 검색어(국립중앙도서관 제목 검색) | `keyword`(100자 이하) |
| GET | `/external/popular-books` | 인기 대출 도서(도서관 정보나루) | `startDt`, `endDt`(`yyyy-MM-dd`, 366일 이하) |
| POST | `/external/pedestrian-route` | 도보 경로(TMAP) | `startX`, `startY`, `endX`, `endY`(X는 경도, Y는 위도, 국내 좌표), `startName`, `endName` |

`/external`은 외부 API의 JSON을 필드 이름 그대로 돌려줍니다. 인기 도서는 같은 기간을 10분 동안 캐시합니다.

| 상태 코드 | `code` | 뜻 |
|---|---|---|
| 400 | `INVALID_INPUT` | 요청 값이 없거나 형식이 잘못됨 |
| 401 | `UNAUTHORIZED` | 로그인이 필요한 API에 토큰이 없거나 만료됐거나 잘못됨 |
| 401 | `INVALID_CREDENTIALS` | 이메일 또는 비밀번호가 틀림 |
| 403 | `EMAIL_NOT_VERIFIED` | 가입할 이메일을 인증하지 않았거나 인증한 지 30분이 지남 |
| 403 | `FORBIDDEN` | 리뷰 본문의 `email`이 로그인한 사용자와 다름 |
| 404 | `BOOK_NOT_FOUND` | 도서를 찾지 못함 |
| 409 | `EMAIL_EXISTS`, `NICKNAME_EXISTS` | 이미 가입된 이메일 또는 사용 중인 닉네임 |
| 415 | `UNSUPPORTED_MEDIA_TYPE` | 요청 본문의 `Content-Type`이 `application/json`이 아님 |
| 429 | `TOO_MANY_REQUESTS` | 시도 횟수 초과. 10분 동안 인증 메일 5번, 코드 확인 5번(새 코드를 받으면 초기화), 로그인 실패 10번까지 허용. `/external`은 1분 동안 IP마다 연관 검색어 60번, 인기 도서 30번, 도보 경로 10번까지 허용하고, 서버 전체 한도(600번, 60번, 100번)도 따로 있음 |
| 502 | `EXTERNAL_API_ERROR` | 외부 API나 메일 서버 호출 실패, 시간 초과, 인증키 미설정 |

오류 본문에는 `timestamp`, `status`, `error`, `path`와 함께 종류를 구분하는 `code`, 안내 문구인 `message`가 들어갑니다. `INVALID_INPUT`에는 잘못된 항목과 이유를 담은 `errors: [{field, message}]`도 있으며, 입력한 값은 되돌려주지 않습니다.

리뷰를 쓰려면 로그인 응답의 `accessToken`을 `Authorization: Bearer <토큰>` 헤더로 보냅니다. 작성자는 토큰으로 정합니다. 리뷰를 조회할 때는 토큰이 선택이고, 보내면 내가 쓴 리뷰의 `writer`가 `true`입니다.

> IP는 서버에 직접 접속한 주소로 셉니다. `X-Forwarded-For` 같은 헤더는 위조할 수 있어 무시합니다. 서버 앞에 리버스 프록시를 두면 모든 사용자가 한 IP로 보이므로 프록시에서 한도를 걸어야 합니다.

## 구동법

### Docker로 실행

Docker와 Docker Compose만 있으면 됩니다.

```bash
cp .env.example .env
# .env에 MARIADB_USERNAME과 MARIADB_PASSWORD를 원하는 값으로 적습니다.
docker compose up --build
```

`docker compose` 명령이 없고 `docker-compose`만 설치된 환경에서는 아래 명령을 포함해 모두 `docker-compose`로 바꿔 실행합니다. (예: `docker-compose up --build`)

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html
- DB: `localhost:3306`, 데이터베이스 `ibooku`

DB를 처음 만들 때 스키마와 데모 데이터가 들어갑니다. **데모 데이터의 도서관, 사용자, 리뷰는 모두 지어낸 가짜입니다.** `demo1@example.com` / `Demo1234!`로 로그인할 수 있고, 서울시청 근처(위도 37.5665, 경도 126.9780)에서 주변 리뷰를 조회할 수 있습니다.

외부 API 키가 없으면 도서 검색과 도서 정보 조회는 502로 응답할 수 있고, 주변 도서관의 대출 가능 여부는 확인할 수 없습니다. 메일 계정이 없으면 새로 가입할 수 없습니다.

`.env`의 DB 계정은 DB를 처음 만들 때만 적용됩니다. 계정을 바꾸거나 데이터를 처음 상태로 되돌리려면 볼륨을 지웁니다.

```bash
docker compose down -v
```

### JDK로 직접 실행

JDK 25가 필요합니다.

```bash
docker compose up -d db
# .env에 SSL_ENABLED=false를 추가합니다.
./gradlew bootRun
```

앱은 실행한 폴더의 `.env`를 읽습니다. DB 주소를 따로 적지 않으면 `localhost:3306`에 접속합니다.

### 테스트

```bash
./gradlew build
```

메모리 DB(H2)와 모의 외부 API를 쓰므로 DB, 키, 네트워크 설정이 필요 없습니다.

## 환경변수

`.env.example`을 `.env`로 복사해 씁니다. `.env`는 커밋하지 않습니다.

| 이름 | 설명 | 기본값 |
|---|---|---|
| `MARIADB_USERNAME`, `MARIADB_PASSWORD` | DB 계정 (필수) | |
| `KEY_NL` | 국립중앙도서관 Open API 인증키 | |
| `KEY_LIBRARY_BIGDATA` | 도서관 정보나루 Open API 인증키 | |
| `KEY_TMAP` | SK open API의 TMAP 앱 키. 없으면 도보 경로만 502로 응답 | |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | 인증 메일을 보낼 계정과 앱 비밀번호 | |
| `JWT_SECRET` | 로그인 토큰을 서명하는 32바이트 이상의 비밀 값. 없으면 임의의 키를 만들어 재시작할 때마다 다시 로그인해야 하고, 짧으면 구동하지 않음 | |
| `SSL_KEYSTORE_PASSWORD` | HTTPS 키 저장소 비밀번호 | |
| `MARIADB_URL` | DB 접속 주소(JDBC) | 직접 실행: `jdbc:mariadb://localhost:3306/ibooku`<br>운영 이미지: `Dockerfile`에 적힌 주소 |
| `SSL_ENABLED` | HTTPS 사용 여부 | `true` (compose는 `false`) |
| `SSL_KEYSTORE` | PKCS12 키 저장소 위치 | `classpath:keystore.p12` |
| `MAIL_HOST`, `MAIL_PORT` | 메일 서버. STARTTLS를 지원해야 함 | `smtp.gmail.com`, `587` |
| `NL_BASE_URL`, `LIBRARY_BIGDATA_BASE_URL`, `TMAP_BASE_URL` | 외부 API 주소. 모의 서버로 바꿀 때 사용 | 실제 API 주소 |
| `CORS_ALLOWED_ORIGINS` | 웹에서 호출할 때 허용할 출처(쉼표로 구분) | 없음 |
| `SWAGGER_ENABLED` | Swagger UI와 OpenAPI 문서 공개 여부. `false`면 관련 주소가 모두 404 | `true` |
| `API_PORT`, `DB_PORT` | compose가 내 컴퓨터에 여는 포트 | `8080`, `3306` |

값을 적지 않는 선택 항목은 `이름=`으로 비워 두지 말고 줄을 지우거나 주석으로 둡니다. 빈 값이 기본값을 덮어씁니다.

### 키 발급 방법

신청 화면은 바뀔 수 있으니 각 누리집의 안내를 함께 확인하세요.

- **국립중앙도서관 (`KEY_NL`)**: [국립중앙도서관](https://www.nl.go.kr)에 통합 회원으로 가입한 뒤 누리집의 Open API 안내에서 인증키를 신청합니다.
- **도서관 정보나루 (`KEY_LIBRARY_BIGDATA`)**: [도서관 정보나루](https://www.data4library.kr)에 가입한 뒤 마이페이지의 인증키 메뉴에서 이용 목적을 적어 신청합니다. 승인된 뒤에 쓸 수 있고 하루 호출 횟수에 제한이 있습니다.
- **TMAP (`KEY_TMAP`)**: [SK open API](https://openapi.sk.com)에 가입해 앱을 만들고 TMAP 상품을 신청하면 앱 키가 발급됩니다. 상품마다 호출 한도가 있으니 신청할 때 확인합니다.
- **메일 (`MAIL_USERNAME`, `MAIL_PASSWORD`)**: Gmail 계정에 2단계 인증을 켠 뒤 [앱 비밀번호](https://myaccount.google.com/apppasswords)를 만들어 `MAIL_PASSWORD`에 적습니다. 계정 비밀번호를 적지 않습니다. ([Google 도움말](https://support.google.com/accounts/answer/185833?hl=ko))
- **로그인 토큰 (`JWT_SECRET`)**: `openssl rand -base64 48`로 직접 만듭니다. 값을 바꾸면 이미 발급한 토큰은 모두 쓸 수 없게 됩니다.
- **HTTPS (`SSL_KEYSTORE_PASSWORD`)**: 키 저장소를 만들 때 정한 비밀번호입니다. 인증서를 새로 받으면 `openssl pkcs12 -export -in fullchain.pem -inkey privkey.pem -out keystore.p12`로 만들고, 그 파일의 위치를 `SSL_KEYSTORE`에 `file:/경로/keystore.p12` 형식으로 적습니다.

## 배포

**지금은 운영 서버가 없어 배포를 꺼 두었습니다.** `main`이나 `develop` 대상 PR과 `main` 푸시에서 GitHub Actions가 빌드와 테스트만 실행하고, 이미지 게시(`publish`)와 서버 배포(`deploy`)는 건너뜁니다.

### 다시 켜는 방법

1. Docker와 MariaDB 10.6 이상이 있는 서버를 준비하고 데이터베이스를 만듭니다. 배포 스크립트는 `omaju`라는 Docker 네트워크를 쓰므로 `docker network create omaju`로 미리 만듭니다.
2. 서버의 `$HOME/ibooku/.env`에 아래 값을 적습니다. 항목별 설명과 발급 방법은 [환경변수](#환경변수)에 있습니다.
3. 저장소의 Settings > Secrets and variables > Actions에서 아래 Secrets를 확인합니다.
4. 같은 화면의 Variables에 `DEPLOY_ENABLED`를 만들고 값을 `true`로 적습니다. 다음 `main` 푸시부터 테스트, 이미지 게시, 서버 배포가 차례로 실행됩니다. 다시 끄려면 변수를 지우거나 다른 값으로 바꿉니다.

| 서버 `.env` | 필요한 때 |
|---|---|
| `MARIADB_URL`, `MARIADB_USERNAME`, `MARIADB_PASSWORD` | 항상. `MARIADB_URL`을 적지 않으면 `Dockerfile`에 적힌 이전 주소에 접속합니다. |
| `JWT_SECRET` | 항상. 없으면 배포할 때마다 모든 사용자가 다시 로그인해야 합니다. |
| `KEY_NL`, `KEY_LIBRARY_BIGDATA`, `KEY_TMAP` | 도서, 도서관, 도보 경로 |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | 항상. 회원가입 인증 메일 |
| `SSL_KEYSTORE`, `SSL_KEYSTORE_PASSWORD` | HTTPS를 앱에서 직접 처리할 때. 아니면 `SSL_ENABLED=false` |

| Actions Secrets | 내용 |
|---|---|
| `DOCKERHUB_USERNAME`, `DOCKERHUB_PASSWORD` | Docker Hub 계정과 액세스 토큰 |
| `DOCKER_IMAGE_API`, `DOCKER_CONTAINER_API` | 이미지 이름(`계정/저장소`)과 컨테이너 이름 |
| `SERVER_HOST`, `SERVER_USERNAME`, `SERVER_KEY` | 배포할 서버의 주소, SSH 계정, SSH 개인키 |

## 라이브러리

| 이름 | 버전 | 용도 |
|---|---|---|
| JDK (Eclipse Temurin) | 25 | 실행 환경 |
| Gradle | 9.9.4 | 빌드 |
| Spring Boot | 4.2.1 | Web MVC, Data JPA, Security, Validation, Mail |
| MariaDB / MariaDB Connector/J | 11.8(로컬) / 3.5.11 | DB |
| springdoc-openapi | 3.3.1 | Swagger UI |
| Gson | 2.14.0 | 외부 API 응답 해석 |
| Lombok | 1.18.48 | 반복 코드 생성 |
| JUnit, H2 | 6.1.3, 2.5.252 | 테스트 |

버전을 따로 적지 않은 라이브러리는 Spring Boot가 관리하는 버전을 씁니다.

## 역할 분담

| 이름 | 담당 |
|---|---|
| 한재용 ([@rigizer](https://github.com/rigizer)) | 백엔드 API, DB 설계, 외부 API 연동, 배포 자동화 |

이 저장소의 커밋 이력으로 확인되는 내용만 적었습니다. 앱은 별도 저장소(`library-android`)에 있습니다.
