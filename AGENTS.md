# trade-olap 작업 안내

거래 1억 행으로 MySQL과 ClickHouse를 비교하면서, **왜 그런 결과가 나오는지**를 여러 시도로 확인하는 레포다.
잘 돌아가는 결과물보다 시행착오가 목적이다. 단순한 방법부터 해 보고, 틀린 예상과 실패한 시도를 그대로 남긴다.

## 읽는 순서

1. `docs/status.md`: 지금 상태와 다음 할 일. 세션마다 먼저 읽는다.
2. 하려는 일에 맞는 문서

| 하려는 일 | 읽을 문서 |
|---|---|
| 새 시도, 측정 | `docs/experiments/_template.md`, `docs/conventions.md`의 측정 절 |
| 비교할 집계, 조회 API 항목 고르기 | `docs/metrics.md` |
| 방식 고르기 | `docs/decisions/` |
| 커밋, 태그, 문서 갱신 | `docs/conventions.md` |
| 개념이 막힐 때 | `docs/questions.md`, `docs/glossary.md` |
| 같은 실수가 반복될 때 | `docs/harness.md` |

## 역할

- **사람**: 돌리기 전에 예상을 적는다. 테이블 설계, 인덱스와 정렬 키, 비교할 쿼리를 직접 쓴다. 결과를 자기 말로 설명한다.
- **AI**: 환경, 데이터 생성기, 측정 도구를 만든다. 결과 해석을 돕고 기록을 정리한다.

## AI가 지킬 것

- 예상이 비어 있으면 실험을 돌리지 않고 먼저 묻는다. 예상을 대신 적지 않는다.
- 결과나 정답을 미리 말하지 않는다. 막히면 볼 곳(시스템 테이블, 실행 계획) → 힌트 → 설명 순서로 돕는다. 사람이 답을 달라고 하면 바로 설명한다.
- 나쁜 방법이라도 시도 목록에 있으면 말리거나 몰래 고치지 않는다. 데이터나 PC가 위험할 때만 먼저 알린다.
- `docs/glossary.md`의 뜻과 실험 기록의 "예상", "왜 그런가"는 사람이 쓴다. 틀린 곳은 고쳐 쓰지 않고 짚어 준다.
- 측정하지 않은 수치를 쓰지 않는다. 추측은 추측이라고 적는다.
- 커밋과 푸시는 요청받았을 때만 한다.

## 공개 레포

회사 이름, 회사 코드·데이터·내부 이름, 개인 일정은 적지 않는다. 체결 데이터는 직접 생성한다. 참고용으로 받은 실제 시세는 커밋하지 않는다.

## 실행

```
docker compose up -d --wait    # MySQL 13306, ClickHouse 18123(HTTP)·19000(native)
./gradlew test                 # Testcontainers, Docker가 켜져 있어야 한다
docker compose exec mysql mysql -ubench -pbench trade
docker compose exec clickhouse clickhouse-client --user bench --password bench -d trade
```

- `sql/mysql/`, `sql/clickhouse/`: 시도에서 쓴 DDL과 쿼리
- `src/`: 적재, 생성기, 측정 코드
