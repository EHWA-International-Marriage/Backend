# API 목록

## 공통

| 경로 | 권한 |
|---|---|
| `/admin/**` | 관리자 |
| `/auth/**` | 로그인한 회원, 관리자 |
| 그 외 | 공개 |

- 인증은 HttpOnly 쿠키로 합니다. 프론트는 요청에 `credentials: 'include'`를 붙입니다.
- 응답 형식은 `{ error, message, data }`이고, 페이지 목록에는 `pageInfo`가 추가됩니다.
- 목록은 `page`(0부터), `size`를 받습니다.
- `/auth/**`, `/admin/**` 요청이 401이면 `POST /sessions/refresh`를 호출한 뒤 원래 요청을 다시 보냅니다. 만료된 access 토큰은 브라우저가 쿠키에서 지우므로 메시지로 구분하지 않습니다.

## 로그인

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| POST | `/sessions` | 로그인 | `loginId`, `password`, `otpCode`(관리자) |
| POST | `/sessions/refresh` | 토큰 재발급 | 쿠키 |
| DELETE | `/sessions` | 로그아웃 | 쿠키 |
| POST | `/auth/otp` | 2단계 인증 키 발급 (관리자) | |
| PUT | `/auth/otp` | 코드 확인 후 2단계 인증 켜기. 다시 로그인 필요 | `code` |

관리자는 2단계 인증을 설정해야 `/admin/**`을 쓸 수 있습니다. 로그인 응답이 401 `인증 코드를 입력해주세요.`이면 코드를 받아 `otpCode`와 함께 다시 보냅니다.

## 회원

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| POST | `/users` | 회원가입 | `loginId`, `password`, `passwordConfirm`, `name`, `phone`, `email`, `nationality`, `agreements[]`, `turnstileToken` |
| GET | `/users/login-id-availability` | 아이디 중복 확인 | `?loginId=` |
| POST | `/login-id-reminders` | 아이디 찾기 (이메일 발송) | `name`, `phone` |
| POST | `/password-resets` | 비밀번호 재설정 메일 요청 | `loginId`, `email` |
| PATCH | `/password-resets` | 새 비밀번호 저장 | `token`, `password`, `passwordConfirm` |
| GET | `/auth/me` | 내 정보 | |
| PATCH | `/auth/me` | 내 정보 수정 | `name`, `phone`, `email`, `nationality` |
| PUT | `/auth/me/password` | 비밀번호 변경 | `currentPassword`, `password`, `passwordConfirm` |
| DELETE | `/auth/me` | 탈퇴 | `password` |
| GET | `/admin/users` | 회원 목록 | `?keyword=&status=` |
| GET | `/admin/users/{id}` | 회원 상세 | |
| PATCH | `/admin/users/{id}/status` | 이용 정지·해제 | `status` |

아이디 찾기와 비밀번호 재설정은 가입 여부와 관계없이 같은 응답을 보냅니다.

## 상담 신청

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| POST | `/consults` | 상담 신청 (비회원 가능) | `name`, `phone`, `country`, `content`, `privacyAgreed`, `turnstileToken` |
| GET | `/consults` | 공개 접수 현황. 가린 이름, 국가, 상태, 날짜만 응답 | |
| GET | `/auth/consults` | 내 상담 목록 | |
| GET | `/auth/consults/{id}` | 내 상담 상세 | |
| GET | `/admin/consults` | 접수 목록 | `?status=&country=` |
| GET | `/admin/consults/{id}` | 접수 상세 (조회 기록 남김) | |
| PATCH | `/admin/consults/{id}` | 상태·메모 수정 | `status`, `adminMemo` |
| DELETE | `/admin/consults/{id}` | 삭제 | |

## 게시판

| 종류 | 읽기 | 쓰기 | 댓글 |
|---|---|---|---|
| `NOTICE` 알림방 | 공개 | 관리자 | 없음 |
| `STORY` 결혼이야기, `LIFE` 사는이야기 | 공개 | 회원 | 회원 |
| `ARCHIVE` 자료실 | 회원 | 관리자 | 없음 |
| `CONSULT` 상담게시판 | 작성자, 관리자 | 회원 | 작성자, 관리자 |

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| GET | `/boards` | 공개 게시판 목록 | `?type=&keyword=` |
| GET | `/boards/{id}` | 공개 글 상세. 비공개 종류는 404 | |
| GET | `/boards/slugs/{slug}` | slug로 공개 글 상세 | |
| GET | `/auth/boards` | 자료실 목록, 내 상담 글 목록 | `?type=` |
| GET | `/auth/boards/{id}` | 글 상세 (권한 확인) | |
| POST | `/auth/boards` | 글쓰기 | `type`, `title`, `content` |
| PUT | `/auth/boards/{id}` | 내 글 수정 | `title`, `content` |
| DELETE | `/auth/boards/{id}` | 내 글 삭제 | |
| POST | `/auth/boards/{id}/comments` | 댓글·상담 답변 작성 | `content` |
| PUT | `/auth/comments/{id}` | 내 댓글 수정 | `content` |
| DELETE | `/auth/comments/{id}` | 댓글 삭제 (작성자, 관리자) | |
| GET | `/admin/boards` | 전체 글 목록 (임시저장·예약 포함) | `?type=&keyword=` |
| GET | `/admin/boards/{id}` | 글 상세 | |
| POST | `/admin/boards` | 글 등록 | `type`, `title`, `content`, `publishedAt`, `fileIds[]`, SEO 항목 |
| PUT | `/admin/boards/{id}` | 글 수정 | 등록과 같음 |
| DELETE | `/admin/boards/{id}` | 글 삭제 | |

- 댓글과 첨부파일은 글 상세 응답에 함께 들어갑니다. 첨부파일은 잠시 동안만 열리는 주소로 내려줍니다.
- SEO 항목: `slug`, `metaTitle`, `metaDescription`, `ogImage`

## 결혼스토리 · 성혼커플

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| GET | `/showcases` | 목록 | `?type=CASE\|COUPLE&country=` |
| GET | `/showcases/{slug}` | 상세 | |
| GET | `/admin/showcases` | 전체 목록 (임시저장·예약 포함) | `?type=&country=` |
| GET | `/admin/showcases/{id}` | 상세 | |
| POST | `/admin/showcases` | 등록 | `type`, `country`, `visaType`, `title`, `summary`, `content`, `result`, `publishedAt`, `fileIds[]`, SEO 항목 |
| PUT | `/admin/showcases/{id}` | 수정 | 등록과 같음 |
| DELETE | `/admin/showcases/{id}` | 삭제 | |

## 국가 현황판 · 파일 · 관리자 기록

| 메서드 | 경로 | 설명 | 요청 |
|---|---|---|---|
| GET | `/countries` | 국가별 상담 가능 상태 | |
| PATCH | `/admin/countries/{country}` | 상태 변경 | `status` |
| POST | `/admin/files` | 파일 업로드. 이미지는 WebP로 변환 | multipart `file` |
| DELETE | `/admin/files/{id}` | 파일 삭제 | |
| GET | `/admin/logs` | 관리자 행동 기록 | `?userId=&action=` |

## SEO

| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/sitemap.xml` | 공개 글과 사례의 사이트맵 (XML) |
| GET | `/redirects` | 이전 slug → 새 slug 목록 |

검색엔진이 보는 주소는 프론트 도메인이므로 프론트에서 두 가지를 연결해야 합니다.

- 사이트맵: 프론트 도메인의 콘텐츠 사이트맵 주소를 이 API로 연결
- 301 리다이렉트: 빌드할 때 `/redirects`를 읽어 리다이렉트 규칙 생성
