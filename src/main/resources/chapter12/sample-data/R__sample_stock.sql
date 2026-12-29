-- 앱을 띄우자마자 이동을 시험할 수 있게 넣는 예시 재고
INSERT INTO warehouse (id, name) VALUES ('SEOUL-1', '서울 제1센터'), ('BUSAN-1', '부산 제1센터');
INSERT INTO stock (warehouse_id, sku, on_hand) VALUES ('SEOUL-1', 'KB-87', 100), ('BUSAN-1', 'KB-87', 0);
