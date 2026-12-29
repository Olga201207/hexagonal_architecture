-- 6장의 V1과 함께 적용한다. 6장에 V2가 생겨도 번호가 겹치지 않도록 장 번호를 앞에 붙인다.
CREATE TABLE freight_quote (
    id                CHAR(36)    CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    from_warehouse_id VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    to_warehouse_id   VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    quantity          BIGINT      NOT NULL,
    won_per_unit      BIGINT      NOT NULL,
    total_won         BIGINT      NOT NULL,
    quoted_at         DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);
