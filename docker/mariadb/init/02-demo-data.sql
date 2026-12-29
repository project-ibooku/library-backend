-- 로컬 확인용 데모 데이터. 도서관, 사용자, 리뷰는 모두 지어낸 가짜이며 실제 인물이나 기관과 관계없다.
-- 좌표만 서울시청 근처(위도 37.5665, 경도 126.9780)를 쓴다.
set names utf8mb4;

insert into library (name, lib_code, address, content, telephone, website, lat, lon) values
    ('[데모] 가짜 도서관 1', 'DEMO01', '서울특별시 데모구 가짜로 1', '평일 09:00~18:00 (가짜 정보)', '02-000-0001', 'https://example.com/library/1', 37.5665, 126.9780),
    ('[데모] 가짜 도서관 2', 'DEMO02', '서울특별시 데모구 가짜로 2', '매일 09:00~22:00 (가짜 정보)', '02-000-0002', 'https://example.com/library/2', 37.5800, 126.9900),
    ('[데모] 가짜 도서관 3', 'DEMO03', '부산광역시 데모구 가짜로 3', '주변 검색에 나오지 않는 먼 도서관 (가짜 정보)', '051-000-0003', 'https://example.com/library/3', 35.1796, 129.0756);

-- 두 계정의 비밀번호는 Demo1234! 이다.
insert into user (email, password, gender, birth, nickname, created_at, updated_at) values
    ('demo1@example.com', '$2y$10$66KulQu9Iri5hsysQDlfV.w5hbMU6wjrdVK4EbBrhsiiRekkuAG9S', 'F', '19990101', '데모일', '2024-08-24 10:00:00', '2024-08-24 10:00:00'),
    ('demo2@example.com', '$2y$10$66KulQu9Iri5hsysQDlfV.w5hbMU6wjrdVK4EbBrhsiiRekkuAG9S', 'M', '19950505', '데모이', '2024-08-24 11:00:00', '2024-08-24 11:00:00');

insert into review (user_id, isbn, content, point, spoiler, lat, lon, created_at, updated_at) values
    (1, '9788936434267', '[데모] 가짜 리뷰입니다.', 4.5, false, 37.5670, 126.9785, '2024-08-25 10:00:00', '2024-08-25 10:00:00'),
    (2, '9788936434267', '[데모] 스포일러가 있는 가짜 리뷰입니다.', 3.0, true, 37.5700, 126.9820, '2024-08-26 10:00:00', '2024-08-26 10:00:00'),
    (2, '9788936434267', '[데모] 위치를 남기지 않은 가짜 리뷰입니다.', 5.0, false, null, null, '2024-08-27 10:00:00', '2024-08-27 10:00:00');
