-- 변경 비용을 재려고 나중에 추가한 필드. 기존 창고에는 별칭이 없으므로 NULL을 허용한다.
ALTER TABLE warehouse ADD COLUMN alias VARCHAR(30);
