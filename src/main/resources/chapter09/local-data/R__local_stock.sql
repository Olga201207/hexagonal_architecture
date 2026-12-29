-- local에서만 넣는 연습용 재고. 창고와 재고를 등록하는 API가 없어서 필요하다.
-- 이 파일을 적용한 DB로 local 없이 띄우면 Flyway가 거부한다. 연습용 DB를 운영 설정으로 쓰는 일이 막힌다.
-- 이미 있는 행은 건드리지 않으므로 다시 띄워도 이동한 결과가 남는다.
INSERT IGNORE INTO warehouse (id, name) VALUES ('SEOUL-1', '서울 1센터'), ('BUSAN-1', '부산 1센터');
INSERT IGNORE INTO stock (warehouse_id, sku, on_hand) VALUES ('SEOUL-1', 'KB-87', 100), ('BUSAN-1', 'KB-87', 0);
