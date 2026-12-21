# MySQL에서 같은 집계를 인덱스 없이, 일반 인덱스로, 커버링 인덱스로 돌리면?

- 날짜 / 단계: 2026-12-16 / C1-1
- 상태: 예상 작성 전

## 예상 (돌리기 전에 직접 적는다. 돌린 뒤에는 고치지 않는다)

- 이럴 것 같다:
  - 인덱스 없이:
  - 일반 인덱스:
  - 커버링 인덱스:
- 이유:

## 방법

- 데이터: 100만 행으로 먼저 확인하고 1억 행에서 다시 잰다. 종목 수, 기간, 분포는 미정 (1-4에서 정한다)
- 환경 (2026-12-17에 실행 중인 컨테이너에서 확인)
  - MySQL 8.4.13 (`mysql:8.4.13`), 컨테이너 상한 CPU 4, 메모리 3 GiB. Docker Desktop, arm64
  - 바꾼 DB 설정 없음. 이미지에 들어 있는 `my.cnf`를 그대로 쓴다

  | 설정 | 값 |
  |---|---|
  | `innodb_buffer_pool_size` | 134217728 (128 MiB) |
  | `innodb_buffer_pool_instances` | 1 |
  | `innodb_buffer_pool_dump_at_shutdown`, `innodb_buffer_pool_load_at_startup` | ON, ON |
  | `innodb_page_size` | 16384 (16 KiB) |
  | `innodb_flush_method` | O_DIRECT |
  | `innodb_parallel_read_threads` | 4 |
  | `innodb_adaptive_hash_index` | OFF |
  | `sort_buffer_size` | 262144 (256 KiB) |
  | `read_rnd_buffer_size` | 262144 (256 KiB) |
  | `tmp_table_size`, `max_heap_table_size` | 16777216 (16 MiB) |
  | `temptable_max_ram` | 1073741824 (1 GiB) |

- 캐시: 1-5 전에 정할 것. 비울지, 첫 실행과 나중 실행 중 무엇을 비교할지는 [questions.md](../questions.md)에 있는 질문이다
- DDL·쿼리
  - 테이블: `sql/mysql/01-trades.sql`
  - 집계 쿼리: `sql/mysql/02-daily-trades.sql` (세 경우 모두 같은 쿼리. 조회할 달은 임시값이고 1-4에서 정한다)
  - 일반 인덱스: `sql/mysql/03-index-normal.sql`
  - 커버링 인덱스: `sql/mysql/04-index-covering.sql`
- 실행 방법과 반복 횟수
  - 경우마다 기본 키와 그 경우의 인덱스만 둔다. 커버링 인덱스를 재기 전에 일반 인덱스를 지운다
  - 경우마다 첫 실행은 따로 적고, 이어서 5번 반복해 p50과 최소~최대를 적는다
  - 값 확인용으로 따로 돌리지 않는다. 경우마다 첫 실행이 돌려준 결과를 저장해 세 경우를 비교하고, 같을 때만 시간을 해석한다
  - 실행 명령과 시간을 재는 도구: 미정

## 결과

| 쿼리 | 시간 p50 | 최소~최대 | 읽은 행 | 읽은 바이트 | 저장 크기 |
|---|---|---|---|---|---|

## 어긋난 점과 이유

- 예상과 다른 것:
- 왜 그런가:
- 근거(실행 계획, 시스템 테이블, 공식 문서):

## 다음 시도

