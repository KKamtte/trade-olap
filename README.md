# trade-olap: 거래 1억 행 집계, MySQL과 ClickHouse는 왜 다른가

> 진행 중. 아직 측정 결과가 없다. 현재 상태는 [docs/status.md](docs/status.md)에 있다.

## 문제

거래 데이터가 쌓일수록 기간·종목별 통계 쿼리가 느려진다. OLAP 저장소로 옮기면 빨라진다고 하는데, 무엇이 얼마나 바꾸는지를 저장 구조 단위로 확인한다.

## 설계

_아직 없음. 고른 방식과 버린 후보는 [docs/decisions](docs/decisions)에 쌓는다._

## 실험 방법

- MySQL 8.4와 ClickHouse 26.8을 같은 상한(CPU 4, 메모리 3GB)의 컨테이너로 띄운다.
- 거래 데이터는 직접 생성한다.
- 시도마다 예상을 먼저 적고 측정한다. 기록은 [docs/experiments](docs/experiments)에 있다.

## 결과

_아직 없음_

## 시행착오

_예상이 틀렸던 시도와 그 이유를 적는다._

## 결론과 한계

_아직 없음_

## 실행

```
docker compose up -d --wait
./gradlew test
```
