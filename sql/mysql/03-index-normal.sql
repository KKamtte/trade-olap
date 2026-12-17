-- C1 시도 1의 일반 인덱스. 1-6에서 실행한다.
CREATE INDEX ix_trades_normal ON trades (symbol, traded_at);
