# 만들 통계 지표

- 조사: 2026-12-17. 증권사 자료에 실제로 쓰이는 지표를 찾고, `sql/mysql/01-trades.sql`의 컬럼으로 계산되는지 맞춰 봤다.
- 다시 맞춤: 2026-12-21. 체결을 일으킨 쪽을 담는 `taker_side`가 생겨 체결강도와 체결금액대별 비중의 매수·매도 구분을 "된다"로 고쳤다.
- 쓰는 곳: C1에서 비교할 집계 쿼리를 고를 때, C5에서 통계 조회 API의 항목을 정할 때
- 상태: 후보 목록이다. 무엇을 만들지는 아직 정하지 않았다. 쿼리, 인덱스, 정렬 키는 여기에 적지 않는다.

빈도는 증권사 리포트 16건 중 나온 횟수다. 검색으로 열리는 자료만 봐서 참고값이다.

## 만들 후보

### 1순위

| 지표 | 빈도 | 집계 성격 | 지금 테이블로 되나 |
|---|---|---|---|
| 기간·종목별 거래대금·거래량·체결 건수 | 거래대금 9/16 | 합계, 행 개수 | 된다 |
| 거래대금 상위 N 종목 | 2/16, 증권사 순위 화면에도 있음 | 합계 후 상위 N | 된다 |
| 시가·고가·저가·종가 | 1/16, 시세 API에는 기본 | 첫값·끝값, 최대·최소 | 된다. 같은 시각의 체결이 여럿일 때 무엇이 먼저인지 정해야 한다 |
| 순매수 금액과 순매수·순매도 상위 N | 13/16, 상위 N 8/16 | 조건부 합계 | 투자자·종목별은 된다. 개인·외국인·기관별은 투자자 유형이 없어서 안 된다 |
| 전 기간 대비 등락률, 거래대금 증가율 | 15/16, 3/16 | 두 기간 비교 | 된다 |
| 20일·60일 평균 거래대금 | 5/16 | 이동 평균 | 된다. 60거래일이 넘는 데이터가 필요하다 |
| 기간 안에 거래한 투자자 수 | 0/16 | 고유 개수 | 된다. 매수자와 매도자에 모두 나온 사람을 한 번만 세야 한다 |

거래한 투자자 수는 본 리포트에 없다. 고유 개수를 세는 지표가 이것뿐이라 DB 비교용으로 넣었다. 협회의 활동계좌수와는 정의가 다르다.

### 2순위

| 지표 | 빈도 | 집계 성격 | 지금 테이블로 되나 |
|---|---|---|---|
| 실현손익·수익률 | 고객 화면 6/10 | 매수·매도 매칭 | 된다. 시작할 때의 보유 수량을 0으로 볼지 정해야 한다. 순서대로 평균 매입가를 이어 가야 해서 가장 어렵다 |
| 누적 순매수 | 9/16 | 윈도우 누적 합 | 투자자·종목별은 된다 |
| 거래대금 비중 | 5/16 | 전체 합 대비 비율 | 종목별, 거래소(KRX·NXT)별로 된다 |
| 평균 체결가(VWAP) | 1/16 | 가중 평균 | 된다. 일별 값을 다시 평균 내면 틀린다 |
| 체결금액대별 비중 | 0/16, 증권사 화면에 있음 | 구간 분포 | 된다. 매수·매도 구분은 `taker_side`로 한다 |
| 52주 최고·최저가 | 4/16 | 긴 구간의 최대·최소 | 1년 치 데이터가 있어야 한다 |
| 체결강도 | 0/16, 증권사 화면에 있음 | 조건부 합계의 비율 | 된다. 매수·매도 체결량은 `taker_side`로 나눈다 |

### 이번에는 뺄 것

| 지표 | 이유 |
|---|---|
| 개인·외국인·기관별 순매수 | 투자자 유형이 없다. 유형을 따로 두면 1순위의 순매수에 붙일 수 있다 |
| 회전율, 시가총액 대비 순매수 | 상장주식수나 시가총액이 필요하다 |
| 예탁금·신용잔고, 공매도·대차, 프로그램 매매 | 체결이 아닌 통계나 구분값이 필요하다 |
| PER·PBR, 지수 대비 수익률, 호가잔량 | 재무, 지수, 호가가 필요하다 |
| 이격도, RSI, MACD, 변동성, 등락 종목 수 | 종가를 구한 뒤의 계산이라 DB 집계 비교에는 덜 맞는다 |
| 체결금액의 중앙값·상위 1% | 쓴 자료를 찾지 못했다. 넣는다면 실험용이라고 밝힌다 |

## 지표 뜻을 정할 때 주의할 점

- **매수/매도 구분의 뜻이 지표마다 다르다.** 순매수와 실현손익은 "그 계좌가 샀나 팔았나"이고, 체결강도는 "어느 쪽 주문이 체결을 일으켰나"로 보는 것이 보통이다. 뒤의 해석은 이번에 연 자료에 명시돼 있지 않아 일반 지식으로 적는다. 이 테이블에서 앞의 뜻은 `buyer_id`·`seller_id`로, 뒤의 뜻은 `taker_side`로 본다.
- **체결 1건에는 산 쪽과 판 쪽이 함께 있다.** 양쪽을 다 세면 시장 전체 순매수는 0이 되고 거래대금은 두 배가 된다. R11의 비중 계산도 매수와 매도를 합친 금액을 쓴다.
- **수수료·세율은 자료마다 다르다.** 키움 도움말도 화면에 따라 세율이 0.23%와 0.3%로 다르다. 고정값으로 믿지 말고 가정으로 적는다.
- **"하루"의 기준을 정해야 한다.** 업비트는 UTC 0시, 빗썸은 KST 0시다. KRX 통계는 거래대금에 모든 거래를 합치지만 시가총액은 정규시장 가격으로 계산한다.

## 지표별 뜻과 계산식

"빈도"는 리서치 16건 중 몇 건인지다. 표·차트·본문 수치로 쓴 경우를 손으로 셌다. 고객용 화면은 10쪽 중 몇 쪽인지 따로 적었다.
계산식 칸의 **(정의 확인)** 은 자료에 식이 적혀 있다는 뜻이고, **(이름대로)** 는 식은 없지만 이름이 곧 합계·개수·최댓값을 뜻하는 경우다.

### 체결 내역으로 계산되는 지표

일반적인 체결 내역을 가정한 분류다. 이 레포의 테이블로 되는지는 위의 [만들 후보](#만들-후보)를 따른다.

| 지표 | 뜻 | 계산식 | 본 곳 | 빈도 | 집계 성격 |
|---|---|---|---|---|---|
| 거래대금 | 기간 동안 거래된 금액 | Σ(가격×수량) (이름대로) | R2 R6 R11~R16, R8은 거래강도의 분모 / KRX 합계·일평균 / KIS 누적 거래대금 | 9/16 | 단순 합계 |
| 거래량 | 기간 동안 거래된 수량 | Σ수량 (이름대로) | R6 차트, R8 선물, R14·R15 평균값 / KRX, KIS, 업비트 | 4/16 | 단순 합계 |
| 체결 건수 | 체결이 몇 번 있었나 | 매수·매도 체결 건수. 순건수 = 매수 건수 - 매도 건수 (정의 확인: 키움 0196) | 키움 0196, KIS 체결금액별 매매비중·대량체결건수 | 0/16 | 행 개수 |
| 거래대금·거래량 상위 N | 많이 거래된 종목 순위 | 종목별 합계를 내림차순 정렬 | R13 ETF TOP 10, R12 거래대금 상위 종목군 / 키움 0184, KIS 거래량순위 | 2/16 | 합계 후 상위 N |
| 시가·고가·저가·종가(캔들) | 구간의 첫·최고·최저·마지막 가격 | 첫 체결가, 최댓값, 최솟값, 마지막 체결가 (정의 확인: 업비트) | R6 지수 캔들 / 업비트, 빗썸, KIS | 1/16 | 첫값·끝값, 최대·최소 |
| 기간 등락률 | 이전 시점보다 얼마나 올랐나 | 업비트는 전일 종가 대비 변동률로 설명. 1D·1W·1M·3M·YTD도 기준 시점만 다름 | R15를 뺀 모든 자료(지수, 업종, 종목) / KIS 전일 대비율 | 15/16 | 끝값끼리 비교, 전 기간 대비 |
| 거래대금 증가율 | 최근 거래가 평소보다 늘었나 | R12: 최근 1개월을 3개월과 비교한 비율 "거래대금 증가(3M 대비 1M, %)". 분모를 평균으로 썼는지는 적혀 있지 않음 | R12 표, R15 전월 대비, R16 전 분기 대비 / KIS 거래량증가율 | 3/16 | 전 기간 대비 |
| N일 평균 거래대금·거래량 | 평소 거래 규모 | N거래일 합계 ÷ N (이름대로) | R6 20일 이동평균선, R14·R15 60일, R16 120일, R11 일평균 / KRX 일평균, KIS 평균 거래대금 | 5/16 | 이동 평균 |
| 순매수 금액·수량 | 산 금액에서 판 금액을 뺀 값 | 매수 - 매도 (이름대로) | **투자자별**로 R1~R13 / KIS 투자자 API. 계좌·종목별은 체결만으로 가능하고, 개인·외국인·기관별은 투자자 구분이 더 필요 | 13/16 | 조건부 합계 |
| 순매수·순매도 상위 N | 누가 무엇을 가장 많이 샀나 | 순매수를 양쪽 끝에서 정렬 | 종목: R1 R2 R4 R5 R8 / 업종: R7 R9 R13 | 8/16 | 상·하위 N |
| 누적 순매수 | 시작일부터 쌓은 순매수 | 일별 순매수를 순서대로 더함. R11은 5일·20일·60일 누적 사용 | R2 R4 R6~R12 | 9/16 | 윈도우 누적 합 |
| 순매수 비율(거래강도) | 거래에서 한 방향 매매가 차지한 비중 | R8: 비차익 매매 금액 ÷ 5거래일 누적 거래대금 (정의 확인) | R8. 원래 값은 프로그램 매매 구분이 필요. 계좌 순매수로 바꾸면 체결만으로 가능하지만 이 조사에서 만든 변형임 | 1/16 | 합계끼리 나눈 비율 |
| 거래대금 비중·점유율 | 전체 중 몇 %인가 | R11: 주체별 매수+매도 금액 합으로 비중 산정 (정의 확인) | R6 R11 R12 R15 R16. 종목별 비중은 체결만으로 가능, 주체·증권사별은 구분값 필요 | 5/16 | 전체 합 대비 비율 |
| 평균 체결가(VWAP) | 수량을 반영한 평균 가격 | Σ(가격×수량) ÷ Σ수량 [검색]. [트레이딩뷰](https://kr.tradingview.com/support/solutions/43000502018/)[페이지]는 체결가 대신 (고+저+종)÷3을 씀 | R13 "분기 VWAP"과 현재 지수의 괴리율 / KIS 가중 평균 주식 가격, 키움 0196 평균가격 | 1/16 | 가중 평균 |
| 체결강도 | 사려는 체결이 우세한가 | 총매수체결량 ÷ 총매도체결량 × 100 (정의 확인: 기사 A7) | 키움 0196 매수비율, 미래에셋 0175, KIS 체결강도 상위 | 0/16 | 조건부 합계의 비율 |
| 체결금액대별 매매비중 | 큰 체결과 작은 체결의 비중 | 체결 1건 금액을 구간으로 나눠 구간별 수량·건수·평균가 (정의 확인: 키움 0196, 300만 원 이하~5억 원 초과 8구간) | 키움 0196, KIS 체결금액별 매매비중 | 0/16 | 구간 분포 |
| 52주 최고·최저, 신고가 | 1년 중 가장 높은·낮은 가격 | 52주 구간의 최댓값·최솟값 (이름대로) | R4 신고가 종목, R14~R16 / 업비트, 빗썸, KIS | 4/16 | 긴 구간의 이동 최대·최소 |
| 이동평균·이격도 | 평균선과 현재가의 거리 | 이동평균 = n일 종가 합 ÷ n, 이격도 = 현재가 ÷ 이동평균 × 100 (정의 확인: 키움) | R6 20·60·120일선 / KIS 이격도 5·10·20·60·120일 | 1/16 | 이동 평균 |
| 실현 변동성 | 가격이 얼마나 출렁이나 | R11: 60일 주가 변동의 표준편차 (정의 확인) | R6 변동성 국면, R11, R13 5년 구간 σ | 3/16 | 이동 표준편차 |
| 상승·하락 종목 수, ADR | 오른 종목이 많은가 | R6은 "20일 등락비율"이라고만 적음. 식은 확인 못 함 | R6 | 1/16 | 종목별 비교 후 개수 |
| 수수료·세금 합계 | 거래 비용 | Σ수수료, Σ세금 (정의 확인: 키움 0329). 세금은 컬럼이 있거나 세율을 정해야 함 | 고객용 화면 H1~H6, H10 / KIS 기간별매매손익 | 0/16, 고객용 7/10 | 단순 합계 |
| 실현손익 | 팔아서 확정된 손익 | (매도체결가 - 매입가) × 매도수량 - 수수료 - 세금. 매입가는 평균 매입가이며 매도 때는 유지 (정의 확인: 키움 0328·0338) | 고객용 화면 H2~H6, H10 / KIS 기간별매매손익 | 0/16, 고객용 6/10 | 매수·매도 매칭, 순서 의존 |
| 실현 수익률 | 산 금액 대비 손익 | 키움 0328: 실현손익 ÷ 총 매수체결금액 × 100 (정의 확인) | 고객용 화면 H2 H4~H7, H10. 화면마다 분모가 다르고 일부는 평가손익 기준 | 0/16, 고객용 6/10 | 매칭 결과의 비율 |
| 거래한 계좌 수 | 몇 명이 거래했나 | 가장 가까운 공식 개념은 활동계좌수: 예탁자산 10만 원 이상 + 최근 6개월에 1번 이상 거래한 계좌 (기사 A7) | 협회 통계를 인용한 기사. "기간 내 거래 계좌 수"는 예탁자산 조건을 뺀 변형 | 0/16 | 고유 개수 |

### 추가 데이터가 필요한 지표

| 지표 | 계산식 | 본 곳 | 빈도 | 더 필요한 것 |
|---|---|---|---|---|
| 투자자 유형별 순매수 | 개인·외국인·기관별 매수 - 매도 | R1~R13 | 13/16 | 투자자 구분 |
| 거래회전율(거래대금 기준) | R11: 1개월 거래대금 ÷ 시가총액 (정의 확인). R12도 거래대금/시가총액(%) | R11 R12 / KRX, KIS | 2/16 | 시가총액 |
| 상장주식 회전율 | 기간 거래량 ÷ 상장주식수 (기사 A7) | KRX 회전율(상장주식·시가총액), KIS, 키움 0184 | 0/16 | 상장주식수 |
| 시가총액 대비 순매수 강도 | R8은 이름에 "시가총액 대비"라고 적음. R12는 분모를 밝히지 않음 | R8 R12 | 2/16 | 시가총액, 투자자 구분 |
| 프로그램 차익·비차익 순매수 | 프로그램 매매의 매수 - 매도 | R2 R3 R5 R6 R8 R10 | 6/16 | 프로그램 매매 구분 |
| 고객예탁금, 신용잔고 | 시점 잔액 | R1 R2 R3 R5 R6 R7 | 6/16 | 협회 잔고 통계 |
| 공매도 거래대금, 대차잔고율 | 식 확인 못 함 | R5 R12 | 2/16 | 공매도·대차 통계 |
| PER, PBR | 주가 ÷ 주당순이익, 주가 ÷ 주당순자산 | R1 R4 R6 R12 R14 R15 등 | 절반 안팎(따로 세지 않음) | 재무, 주식수 |
| 지수 대비 상대수익률 | 종목 수익률과 지수 수익률의 차이 | R14 R16, R15는 상대지수 차트 | 3/16 | 지수 |
| 평가손익 | (현재가 - 매입가) × 보유량 - 비용 (정의 확인: 키움 0338) | H4 H6 H10 | 고객용 3/10 | 현재가(마지막 체결가로 대신할 수는 있음) |
| 기간 투자평잔 기준 수익률 | 식 확인 못 함 | H7 | 고객용 1/10 | 일별 잔고, 입출금 |
| 호가잔량 순위 | 식 확인 안 함 | KIS 순위 목록 | 0/16 | 호가 |

### 가상자산 거래소와 비교

| 항목 | 업비트 | 빗썸 | 주식 자료와 다른 점 |
|---|---|---|---|
| 캔들 | 시·고·저·종가, 누적 거래금액, 누적 거래량 | 필드 확인 못 함(문서 목차만 열림) | 업비트는 **체결이 없는 구간의 캔들을 만들지 않는다** |
| 누적 거래대금 | UTC 0시 기준과 최근 24시간 두 가지 | KST 0시 기준과 최근 24시간 두 가지 | 24시간 거래라 "하루"의 기준 시각을 따로 정한다 |
| 매수·매도 | 현재가에 없음 | 누적 매수량·누적 매도량 제공 | 빗썸 값으로 체결강도와 비슷한 비율을 낼 수 있다 |
| 52주 최고·최저 | 가격과 달성일 | 가격과 달성일 | 주식과 같은 개념 |

## 본 자료

확인 수준은 이렇게 표시한다.

| 표시 | 뜻 |
|---|---|
| [원문] | PDF에서 글자를 추출하거나 쪽을 그림으로 띄워 직접 읽음 |
| [페이지] | 웹 페이지나 공식 코드 파일을 WebFetch로 열어 항목을 확인함. 도구가 정리해 준 내용이라 글자 그대로의 인용은 아님 |
| [검색] | 검색 결과 요약만 봄 |

### 리서치 자료 [원문]

| 번호 | 자료 | 발행처 | 날짜 | 종류 |
|---|---|---|---|---|
| R1 | [KB 리서치 장마감코멘트](https://stock.pstatic.net/stock-research/market/58/20260803_market_402574000.pdf) | KB증권 | 2026-07-31 | 일일 시황 |
| R2 | [Yuanta Morning Snapshot](https://stock.pstatic.net/stock-research/market/18/20260806_market_946774000.pdf) | 유안타증권 | 2026-08-06 | 일일 시황 |
| R3 | [DAOL Daily Morning Brief](https://file.alphasquare.co.kr/media/pdfs/market-report/Daily20261207%EB%8B%A4%EC%98%AC%ED%88%AC%EC%9E%90%EC%A6%9D%EA%B6%8C.pdf) | 다올투자증권 | 2026-12-07 | 일일 시황 |
| R4 | [신한 Daily Market Digest](https://file.alphasquare.co.kr/media/pdfs/market-report/Daily20261207%EC%8B%A0%ED%95%9C%ED%88%AC%EC%9E%90%EC%A6%9D%EA%B6%8C.pdf) | 신한투자증권 | 2026-12-07 | 일일 시황 |
| R5 | [Start With IBKS](https://file.alphasquare.co.kr/media/pdfs/market-report/_IBKS20251212IBK%ED%88%AC%EC%9E%90%EC%A6%9D%EA%B6%8C.) | IBK투자증권 | 2025-12-12 | 일일 시황 |
| R6 | [Market Nowcast "압축장세"](https://file.alphasquare.co.kr/media/pdfs/market-report/_Market20261207SK%EC%A6%9D%EA%B6%8C.pdf) | SK증권 | 2026-12-07 | 주간 전략 |
| R7 | [12월 2주 주식시황](https://file.alphasquare.co.kr/media/pdfs/market-report/_%EC%A3%BC%EC%8B%9D%EC%8B%9C%ED%99%A920261204%EC%9C%A0%EC%95%88%ED%83%80%EC%A6%9D%EA%B6%8C.pdf) | 유안타증권 | 2026-12-04 | 주간 전략 |
| R8 | [Weekly Flow Monitor](https://securities.miraeasset.com/bbs/download/2148216.pdf?attachmentId=2148216) | 미래에셋증권 | 2026-11-02 | 주간 수급 |
| (제외) | [Weekly Flow Monitor 전주 호](https://securities.miraeasset.com/bbs/download/2148032.pdf?attachmentId=2148032) | 미래에셋증권 | 2026-10-26 | R8과 같은 시리즈, 앞부분만 읽음 |
| R9 | [돌아오지 않는 외국인](https://home.imeritz.com/include/resource/research/WorkFlow/20261012082348208K_02.pdf) | 메리츠증권 | 2026-10-12 | 주간 퀀트/ETF |
| R10 | [주간 파생시황](https://stock.pstatic.net/stock-research/invest/16/20260724_invest_393959000.pdf) | 한화투자증권 | 2026-07-24 | 주간 파생 |
| R11 | [수급의 정석, 구조와 알파](https://stock.pstatic.net/stock-research/invest/15/20260423_invest_664266000.pdf) | 대신증권 | 2026-04-23 | 퀀트/수급(100쪽, 앞부분과 지표 관련 부분 위주로 읽음) |
| R12 | [실전 퀀트: 또 다른 실적주를 찾아서](https://stock.pstatic.net/stock-research/invest/57/20260429_invest_959816000.pdf) | 하나증권 | 2026-04-29 | 퀀트 |
| R13 | [퀀트COMMENT 디레버리징 이후](https://stock.pstatic.net/stock-research/invest/64/20260803_invest_226952000.pdf) | SK증권 | 2026-08-03 | 퀀트 |
| R14 | [삼성증권(016360) Company Brief](https://stock.pstatic.net/stock-research/company/61/20260512_company_345510000.pdf) | iM증권 | 2026-05-12 | 종목 |
| R15 | [키움증권(039490) 기업분석](https://stock.pstatic.net/stock-research/company/57/20260209_company_447570000.pdf) | 하나증권 | 2026-02-09 | 종목 |
| R16 | [한국금융지주(071050) Results Comment](https://stock.pstatic.net/stock-research/company/15/20260807_company_72733000.pdf) | 대신증권 | 2026-08-07 | 종목 |

종목 리포트 3건은 모두 증권업 종목이다. 본문에 시장 거래대금 이야기가 다른 업종보다 많이 나오므로, 거래대금 빈도는 조금 높게 잡혔을 수 있다.

### 고객용 화면 도움말 [페이지]

도움말에는 발행일이 적혀 있지 않았다(열람일 2026-12-17).

| 번호 | 자료 | 확인한 항목 |
|---|---|---|
| H1 | [키움 0365 거래내역(결제기준)](https://download.kiwoom.com/hero4_help_new/0365.htm) | 매수합계, 매도합계, 세금계. 열 이름은 이미지라 확인 못 함 |
| H2 | [키움 0328 일별 종목별 실현손익](https://download.kiwoom.com/hero4_help_new/0328.htm) | 매입가, 매도체결가, 실현손익, 수익률, 수수료, 세금과 계산식 |
| H3 | [키움 0329 일별 실현손익](https://download.kiwoom.com/hero4_help_new/0329.htm) | 일자별·기간 합계 매수금액, 매도금액, 실현손익, 수수료, 세금 |
| H4 | [키움 0338 실시간 잔고](https://download.kiwoom.com/hero4_help_new/0338.htm) | 실현손익, 평가손익, 평균 매입가, 수익률과 계산식 |
| H5 | [키움 0353 당일매매일지](https://download.kiwoom.com/hero4_help_new/0353.htm) | 종목별 매수·매도 수량과 금액, 손익, 수익률 |
| H6 | [키움 0356 종목별당일손익](https://download.kiwoom.com/hero4_help_new/0356.htm) | 실현손익, 평가손익, 수익률 |
| H7 | [키움 0390 기간별수익률현황](https://download.kiwoom.com/hero4_help_new/0390.htm) | 기간 수익률, 기간내총투자평잔. 계산식 없음 |
| H8 | [미래에셋 0650 거래내역 조회](https://securities.miraeasset.com/kairos/0650.htm) | 기간·종목·거래구분별 내역. 집계 지표 없음 |
| H9 | [삼성 4513 거래내역](https://www.samsungpop.com/contents/popdts/help/4513.html) | 거래구분, 수량, 정산금액. 집계 지표 없음 |
| H10 | [유안타 6103 체결기준 잔고평가](https://www.myasset.com/mynetwhelp/6103.html) | 매매손익, 평가손익, 수익률, 보유비중, 수수료 |

### 정의를 확인한 보조 자료

| 번호 | 자료 | 수준 |
|---|---|---|
| A1 | 한국투자증권 공식 저장소 [open-trading-api](https://github.com/koreainvestment/open-trading-api)의 `examples_llm/domestic_stock/` 항목 이름표 9개: [거래량순위](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/volume_rank/chk_volume_rank.py), [현재가](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/inquire_price/chk_inquire_price.py), [투자자](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/inquire_investor/chk_inquire_investor.py), [체결강도 상위](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/volume_power/chk_volume_power.py), [체결금액별 매매비중](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/tradprt_byamt/chk_tradprt_byamt.py), [대량체결건수](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/bulk_trans_num/chk_bulk_trans_num.py), [이격도](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/disparity/chk_disparity.py), [신고·신저 근접](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/near_new_highlow/chk_near_new_highlow.py), [기간별매매손익](https://raw.githubusercontent.com/koreainvestment/open-trading-api/main/examples_llm/domestic_stock/inquire_period_trade_profit/chk_inquire_period_trade_profit.py) | [페이지] 이름만 있고 계산식은 없음 |
| A2 | [KIS Developers API 분류](https://apiportal.koreainvestment.com/apiservice-category): 순위분석 22개, 시세분석 목록 | [페이지] |
| A3 | KRX 정보데이터시스템 쉬운 통계 [상장·거래 기간 통계](https://data.krx.co.kr/contents/MDC/EASY/main/MDCEASY003.jsp), [일 종합](https://data.krx.co.kr/contents/MDC/EASY/main/MDCEASY002.jsp), [ETF·ETN·ELW](https://data.krx.co.kr/contents/MDC/EASY/main/MDCEASY008.jsp) | [페이지] |
| A4 | [키움 0196 체결금액대별 매매비중](https://download.kiwoom.com/hero4_help_new/0196.htm), [키움 0184 당일거래상위](https://download.kiwoom.com/hero4_help_new/0184.htm), [키움 기술적 지표 안내](https://www.kiwoom.com/wm/fnd/fs010/fndTechIndiGuidePop) | [페이지] |
| A5 | [미래에셋 0175 체결강도 순위](https://securities.miraeasset.com/kairos/0175.htm) | [페이지] 100 기준 해석만 있고 식은 없음 |
| A6 | 업비트 [현재가](https://docs.upbit.com/kr/reference/list-tickers), [분 캔들](https://docs.upbit.com/kr/reference/list-candles-minutes), [일 캔들](https://docs.upbit.com/kr/reference/list-candles-days) / 빗썸 [현재가 WebSocket](https://apidocs.bithumb.com/v2.1.5/reference/현재가-ticker) | [페이지] |
| A7 | 기사: [활동계좌 정의(한국경제, 2026-06-29)](https://www.hankyung.com/article/2026062949231), [상장주식 회전율 정의(아주경제, 2018-07-03)](https://www.ajunews.com/view/20180703174411685), [체결강도 식(서울경제, 2022-07-25)](https://m.sedaily.com/article/13446213) | [페이지] 공식 통계 화면이 아니라 기사 |

## 확인하지 못한 것

- **네이버 금융 리서치 목록**: 도구에서 접근이 막혔다. 검색에 나온 PDF만 열었으므로 자료 선택이 무작위가 아니고, 빈도는 참고값이다.
- **한경 컨센서스**: 이번에는 열어 보지 않았다.
- **월간 거래보고서(월간 매매내역 통지) 실물과 법정 기재 항목**: 공개 양식이나 시행령 본문을 찾지 못했다. 계약서 양식에 "월간 매매내역, 월말 잔액·잔량" 통지 조항이 있다는 것만 [검색]으로 봤다.
- **거래내역 엑셀의 실제 열 이름**: 로그인 뒤에 있거나 이미지로만 있어 확인하지 못했다.
- **KRX 회전율의 공식 계산식**: 통계 화면에는 항목 이름만 있다. 상장주식 회전율 식은 기사에서 확인했다.
- **금융투자협회 통계 화면(freesis)**: 메뉴가 열리지 않아 활동계좌수 정의는 기사로 대신했다.
- **키움 REST API 응답 항목, 빗썸 캔들 항목**: 공식 명세를 열지 못했다.
- **KIS 지표의 계산식**: 공식 저장소에는 항목 이름만 있어 식은 확인하지 못했다.
