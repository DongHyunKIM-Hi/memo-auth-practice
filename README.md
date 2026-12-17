# memo-auth-practice

인증·인가 복습 프로젝트입니다. 인증·인가가 하나도 없는 **메모 API**에 자기 신고, 세션, 필터·인터셉터, 로그인, 스프링 시큐리티, CSRF·CORS, JWT, 재발급권을 한 단계씩 붙입니다.

단계마다의 요구사항·스타터 코드·확인 방법·정답 코드는 수업 교안의 「인증·인가 복습 프로젝트 — 메모 API」 페이지에 있습니다.

| 브랜치·태그 | 들어 있는 것 |
| --- | --- |
| `main` | 시작 코드(Stage 0). 회원·메모 엔티티, 메모 CRUD, 관리자용 회원 목록 API, 실습용 시드 데이터. **인증·인가 코드는 없습니다** |
| `answer-stage-1` … `answer-stage-7` | 각 단계를 끝낸 정답 코드 |
| `answer` | 마지막 단계(Stage 7)까지 끝낸 코드. 커밋 하나가 단계 하나입니다 |

## 단계

| 단계 | 토픽 | 하는 일 |
| --- | --- | --- |
| 1 | 자기 신고 | 메모에 작성자·비밀 여부를 붙이고, `X-Member-Id` 헤더로 신원을 받아 403 규칙을 겁니다 |
| 2 | 세션·필터·인터셉터 | 세션으로 최근 본 메모를 기억하고, 필터(401)와 인터셉터(403)로 문에서 검사합니다 |
| 3 | 로그인 | 가입·로그인을 만들고, 신원을 헤더 대신 세션에서 꺼냅니다 |
| 4 | 스프링 시큐리티 | 손으로 만든 검사를 스프링 시큐리티로 바꾸고, 비밀번호를 BCrypt로 저장합니다 |
| 5 | 세션 보안 | CSRF 토큰, CORS, 세션 번호 교체, 동시 로그인 제한을 겁니다 |
| 6 | JWT | 세션 대신 도장 찍힌 출입증(Access Token)으로 신원을 확인합니다 |
| 7 | 재발급권 | 재발급권(Refresh Token)을 DB에 두고, 쓸 때마다 새것으로 바꿉니다 |

## 다 만들면

Stage 2를 끝내면 아래 표가 다 채워집니다(회원 목록은 Stage 2에서 막습니다). 그 뒤 단계에서 바뀌는 것은 "신원을 어디서 알아내느냐"와 X 자리의 응답 코드뿐이고, O와 X는 그대로입니다.

| 기능 | 요청 | 로그인 안 함 | 일반 회원 | 작성자 | 관리자 |
| --- | --- | --- | --- | --- | --- |
| 메모 목록 | `GET /api/memos` | O | O | O | O |
| 공개 메모 상세 | `GET /api/memos/{id}` | O | O | O | O |
| 비밀 메모 상세 | `GET /api/memos/{id}` | X | X (403) | O | O |
| 메모 쓰기 | `POST /api/memos` | X | O | - | O |
| 메모 고치기 | `PATCH /api/memos/{id}` | X | X (403) | O | X (403) |
| 메모 지우기 | `DELETE /api/memos/{id}` | X | X (403) | O | O |
| 회원 목록 | `GET /api/admin/members` | X | X (403) | - | O |

## 실행

PostgreSQL에 데이터베이스를 하나 만듭니다.

```sql
CREATE DATABASE memo_auth;
```

접속 정보는 `src/main/resources/application.yml` 에 있습니다(사용자 `postgres`, 비밀번호 `postgres`). 본인 비밀번호가 다르면 `password` 줄을 고칩니다. 테이블은 앱을 켤 때마다 지우고 새로 만들고, 그때마다 아래 회원 셋과 메모 셋이 들어갑니다(`config/DataInitializer.java`).

| 번호 | 회원 | 역할 | 비밀번호(Stage 3부터) |
| --- | --- | --- | --- |
| 1 | `member1@example.com` 관리자 | ADMIN | `admin1234` |
| 2 | `member2@example.com` 열공회원 | USER | `pass1234` |
| 3 | `member3@example.com` 새싹회원 | USER | `pass1234` |

| 번호 | 메모 | 작성자·공개 여부(Stage 1부터) |
| --- | --- | --- |
| 1 | JPA 지연 로딩 정리 | 열공회원 · 공개 |
| 2 | 수료 후 진로 고민 | 열공회원 · 비밀 |
| 3 | @Transactional 붙이는 자리 | 새싹회원 · 공개 |

JDK 17이 필요합니다. 프로젝트 폴더에서 실행합니다.

```shell
./gradlew bootRun
```

Windows 명령 프롬프트에서는 `gradlew.bat bootRun`, PowerShell에서는 `.\gradlew.bat bootRun` 입니다. IntelliJ에서 `MemoApplication` 을 실행해도 됩니다. 코드를 고친 뒤에는 앱을 껐다가 다시 띄웁니다.

## 진행 방법

단계마다 브랜치를 만들어 작업하고, 끝나면 main에 병합합니다. 커밋 메시지는 `[stage-N] 무엇을 했는지` 형식으로 씁니다.

```shell
git switch -c stage-1
# … 작업 …
git commit -am "[stage-1] 작성자·비밀 메모와 X-Member-Id 자기 신고"
git switch main
git merge stage-1
```

앞 단계를 끝내지 못했으면 그 단계의 정답에서 이어 갑니다.

```shell
git switch -c stage-3 answer-stage-2
```

내 코드와 정답을 비교하려면 `git diff answer-stage-3 -- src` 를 씁니다.
