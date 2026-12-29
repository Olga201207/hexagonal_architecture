-- 네 전략이 같은 테이블을 쓴다. 전략의 차이가 스키마가 아니라 코드에만 있게 하기 위해서다.
CREATE TABLE warehouse (
    id     VARCHAR(32)  NOT NULL PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    closed BOOLEAN      NOT NULL
);

CREATE TABLE warehouse_zone (
    warehouse_id VARCHAR(32) NOT NULL REFERENCES warehouse (id),
    zone_code    VARCHAR(32) NOT NULL,
    PRIMARY KEY (warehouse_id, zone_code)
);

INSERT INTO warehouse (id, name, closed) VALUES ('SEOUL-1', '서울 센터', FALSE), ('OLD-1', '옛 센터', TRUE);
INSERT INTO warehouse_zone (warehouse_id, zone_code) VALUES ('SEOUL-1', 'B'), ('SEOUL-1', 'A');
