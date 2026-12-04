# ERD

모든 테이블에는 `id`(PK, auto increment), `created_at`, `updated_at`이 있습니다(`BaseTimeEntity`). 아래 그림에서는 생략했습니다.
설명에 `NULL`이 없는 컬럼은 모두 필수입니다.

```mermaid
erDiagram
    users ||--o{ terms_agreements : "동의"
    users |o--o{ consults : "신청 (비회원은 NULL)"
    users ||--o{ boards : "작성"
    users ||--o{ comments : "작성"
    users ||--o{ files : "업로드"
    users ||--o{ admin_logs : "관리자 행동"
    boards ||--o{ comments : "답변·댓글"
    boards |o--o{ files : "첨부"
    showcases |o--o{ files : "사진"

    users {
        varchar(30) login_id UK "영문·숫자·_ 3자 이상"
        varchar(60) password "BCrypt"
        varchar(255) otp_secret "NULL, AES 암호화, 관리자 2단계 인증 키"
        varchar(50) name
        varchar(255) phone "AES 암호화"
        char(64) phone_hash UK "HMAC-SHA256, 중복 가입 확인용"
        varchar(500) email "AES 암호화"
        char(2) nationality "NULL, 국적 (ISO 두 글자 코드)"
        varchar(20) role "USER, ADMIN"
        varchar(20) status "ACTIVE, SUSPENDED, WITHDRAWN"
        datetime withdrawn_at "NULL"
    }

    terms_agreements {
        bigint user_id FK
        varchar(30) type "SERVICE, PRIVACY, MARRIAGE_STANDARD(선택)"
        varchar(20) version "약관 버전"
        boolean agreed
        datetime agreed_at "NULL, 동의한 시각"
    }

    consults {
        bigint user_id FK "NULL, 비회원 신청"
        varchar(50) name
        varchar(255) phone "AES 암호화"
        varchar(20) country "희망 국가"
        text content
        varchar(20) status "RECEIVED, IN_PROGRESS, DONE"
        text admin_memo "NULL, 관리자만 조회"
        datetime privacy_agreed_at "개인정보 수집 동의 시각"
    }

    boards {
        bigint user_id FK "작성자"
        varchar(20) type "NOTICE, CONSULT, ARCHIVE, STORY, LIFE"
        varchar(200) title
        mediumtext content "jsoup으로 정화한 HTML"
        datetime published_at "NULL이면 임시저장, 미래면 예약 발행"
        varchar(100) slug UK "NULL, 관리자가 지정"
        varchar(100) meta_title "NULL"
        varchar(200) meta_description "NULL"
        varchar(500) og_image "NULL"
    }

    comments {
        bigint board_id FK
        bigint user_id FK "작성자"
        varchar(2000) content
    }

    showcases {
        varchar(20) type "CASE(결혼스토리), COUPLE(성혼커플)"
        varchar(20) country
        varchar(20) visa_type "NULL, 예: F-6"
        varchar(200) title
        varchar(500) summary
        mediumtext content "jsoup으로 정화한 HTML"
        varchar(200) result "NULL, 예: 첫 신청에 F-6 발급"
        datetime published_at "NULL이면 임시저장, 미래면 예약 발행"
        varchar(100) slug UK
        varchar(100) meta_title "NULL"
        varchar(200) meta_description "NULL"
        varchar(500) og_image "NULL"
    }

    files {
        bigint user_id FK "올린 관리자"
        bigint board_id FK "NULL"
        bigint showcase_id FK "NULL"
        varchar(255) object_key UK "S3 키, UUID 파일명"
        varchar(255) original_name
        varchar(100) content_type
        bigint size "바이트"
        int sort_order "0번이 대표 이미지"
    }

    slug_histories {
        varchar(20) target_type "BOARD, SHOWCASE"
        bigint target_id
        varchar(100) slug "이전 slug"
    }

    country_statuses {
        varchar(20) country UK
        varchar(20) status "AVAILABLE, PAUSED"
    }

    admin_logs {
        bigint user_id FK "관리자"
        varchar(50) action "예: CONSULT_READ, USER_SUSPEND"
        bigint target_id
        varchar(45) ip
    }
```

## 인덱스

PK·FK·UK 외에 추가할 것만 적었습니다.

| 테이블 | 인덱스 | 용도 |
|---|---|---|
| `terms_agreements` | UNIQUE (`user_id`, `type`, `version`) | 같은 약관 중복 저장 방지 |
| `boards` | (`type`, `published_at`) | 게시판 목록 |
| `showcases` | (`type`, `published_at`) | 사례·커플 목록 |
| `consults` | (`status`, `created_at`) | 관리자 접수 목록 |
| `slug_histories` | UNIQUE (`target_type`, `slug`) | 이전 주소 찾기 |
