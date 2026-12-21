-- 국내 주식 체결 테이블. 한 행은 매수자와 매도자 사이의 체결 한 건이다.
-- C1 시도 1의 출발점이라 기본 키 말고는 인덱스가 없다.
CREATE TABLE trades (
    trade_id        BIGINT        NOT NULL COMMENT '체결 번호',
    buyer_order_id  BIGINT        NOT NULL COMMENT '매수 주문번호',
    seller_order_id BIGINT        NOT NULL COMMENT '매도 주문번호',
    traded_at       DATETIME(6)   NOT NULL COMMENT '거래 시각, 한국 시간(KST)',
    taker_side      ENUM('BUY','SELL') NOT NULL COMMENT '체결을 일으킨 쪽(테이커). BUY 또는 SELL',
    symbol          CHAR(6)       NOT NULL COMMENT '종목 코드. 예: 005930',
    exchange        CHAR(3)       NOT NULL COMMENT '체결된 거래소. KRX 또는 NXT',
    buyer_id        BIGINT        NOT NULL COMMENT '매수자',
    seller_id       BIGINT        NOT NULL COMMENT '매도자',
    price           DECIMAL(11,2) NOT NULL COMMENT '체결 단가(원)',
    quantity        DECIMAL(11,2) NOT NULL COMMENT '체결 수량(주)',
    amount          DECIMAL(17,4) NOT NULL COMMENT '거래 금액(원) = price * quantity',
    buyer_fee       DECIMAL(13,4) NOT NULL COMMENT '매수 수수료(원). 무료면 0',
    seller_fee      DECIMAL(13,4) NOT NULL COMMENT '매도 수수료(원). 무료면 0',
    seller_tax      DECIMAL(13,4) NOT NULL COMMENT '매도 세금(원)',
    PRIMARY KEY (trade_id)
) COMMENT = '주식 체결';
