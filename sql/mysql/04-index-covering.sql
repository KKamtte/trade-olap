-- C1 시도 1의 커버링 인덱스. 02-daily-trades.sql이 쓰는 컬럼이 모두 들어 있다. 1-6에서 실행한다.
CREATE INDEX ix_trades_covering ON trades (symbol, traded_at, amount, quantity);
