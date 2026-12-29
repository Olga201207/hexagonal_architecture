-- 코드와 키는 ascii_bin이다. 도메인의 equals처럼 대소문자를 구분한다.
CREATE TABLE warehouse (
    id   VARCHAR(32)  CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

-- 창고와 SKU마다 한 행. 동시 이동을 줄 세우는 잠금 대상이다.
CREATE TABLE stock (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    warehouse_id VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    sku          VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    on_hand      BIGINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_stock_warehouse_sku UNIQUE (warehouse_id, sku),
    CONSTRAINT fk_stock_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouse (id),
    -- 도메인 규칙이 뚫렸을 때의 마지막 방어선
    CONSTRAINT ck_stock_on_hand CHECK (on_hand >= 0)
);

-- 추가만 하는 이동 기록
CREATE TABLE stock_transfer (
    id                BINARY(16)  NOT NULL,
    idempotency_key   VARCHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    sku               VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    from_warehouse_id VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    to_warehouse_id   VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    quantity          BIGINT      NOT NULL,
    transferred_at    DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_stock_transfer_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT fk_stock_transfer_from FOREIGN KEY (from_warehouse_id) REFERENCES warehouse (id),
    CONSTRAINT fk_stock_transfer_to FOREIGN KEY (to_warehouse_id) REFERENCES warehouse (id),
    CONSTRAINT ck_stock_transfer_quantity CHECK (quantity > 0)
);
