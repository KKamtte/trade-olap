-- 한 종목이 한 달 동안 하루에 얼마나 거래됐나: 거래대금, 거래량, 체결 건수
-- 2026년 11월은 임시값이다. 실제 달은 1-4에서 데이터 기간이 정해지면 고른다.
-- KRX와 NXT를 합치고, 체결이 없는 날은 행이 없다.
SELECT
    DATE(traded_at) AS trade_date,
    SUM(amount)     AS total_amount,
    SUM(quantity)   AS total_quantity,
    COUNT(*)        AS trade_count
FROM trades
WHERE symbol = '005930'
  AND traded_at >= '2026-11-01'
  AND traded_at <  '2026-12-01'
GROUP BY DATE(traded_at)
ORDER BY trade_date;
