-- 실행하자마자 두 구현을 비교할 수 있게 넣는 예시 재고
insert into layered_stock (warehouse_id, sku, on_hand, version) values ('SEOUL-1', 'SKU-1', 3, 0), ('BUSAN-1', 'SKU-1', 0, 0);
insert into improved_stock (warehouse_id, sku, on_hand, version) values ('SEOUL-1', 'SKU-1', 3, 0), ('BUSAN-1', 'SKU-1', 0, 0);
