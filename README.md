# ev-stats

전기차 충전소 조회 + 상태 이력 기반 통계 웹사이트.
"언제 가면 한가한가, 믿을 만한 충전기인가"에 답한다.

## 구조

| 경로 | 내용 |
|---|---|
| `backend/` | Java 21 + Spring Boot 3.5 수집기·조회 API |
| `frontend/` | Next.js (예정) |
| `docs/` | API 확인 결과, 운영 일지 |

## 로컬 실행 (backend)

```bash
cd backend
docker compose up -d
./gradlew bootRun
curl localhost:8080/actuator/health
```

## 데이터 출처

한국환경공단 전기자동차 충전소 정보 (공공데이터포털) — 표시 방식은 이용 조건 확인 후 확정
