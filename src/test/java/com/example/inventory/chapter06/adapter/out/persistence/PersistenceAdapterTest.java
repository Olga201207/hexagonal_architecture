package com.example.inventory.chapter06.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter06.application.port.out.StockSummary;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockTransfer;
import com.example.inventory.chapter04.domain.StockTransferId;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter06.support.MySqlTestConfiguration;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Tag("integration")
@DataJpaTest
@ActiveProfiles("chapter06")
@Import({MySqlTestConfiguration.class, StockPersistenceAdapter.class,
        StockTransferPersistenceAdapter.class, StockPersistenceMapper.class})
class PersistenceAdapterTest {

    private static final WarehouseId SEOUL = new WarehouseId("SEOUL");
    private static final WarehouseId BUSAN = new WarehouseId("BUSAN");
    private static final Sku KEYBOARD = new Sku("KB-87");
    private static final StockId SEOUL_KEYBOARD = new StockId(SEOUL, KEYBOARD);

    @Autowired
    private StockPersistenceAdapter stockAdapter;

    @Autowired
    private StockTransferPersistenceAdapter transferAdapter;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM stock_transfer");
        jdbcTemplate.update("DELETE FROM stock");
        jdbcTemplate.update("DELETE FROM warehouse");
        jdbcTemplate.update("INSERT INTO warehouse (id, name) VALUES ('SEOUL', '서울 센터'), ('BUSAN', '부산 센터')");
    }

    @Test
    void 저장한_재고를_다시_조회하면_같은_상태다() {
        stockAdapter.save(Stock.restore(SEOUL_KEYBOARD, new Quantity(100)));
        flushAndClear();

        assertThat(stockAdapter.findById(SEOUL_KEYBOARD)).get()
                .extracting(Stock::id, Stock::onHand)
                .containsExactly(SEOUL_KEYBOARD, new Quantity(100));
    }

    @Test
    void 이미_있는_재고를_저장하면_행을_늘리지_않고_수량만_바꾼다() {
        insertStock("SEOUL", "KB-87", 100);

        Stock stock = stockAdapter.findByIdForUpdate(SEOUL_KEYBOARD).orElseThrow();
        stock.ship(new Quantity(30));
        stockAdapter.save(stock);
        flushAndClear();

        assertThat(jdbcTemplate.queryForList("SELECT on_hand FROM stock", Long.class)).containsExactly(70L);
    }

    @Test
    void 없는_재고는_빈_값으로_돌려준다() {
        assertThat(stockAdapter.findById(SEOUL_KEYBOARD)).isEmpty();
        assertThat(stockAdapter.findByIdForUpdate(SEOUL_KEYBOARD)).isEmpty();
    }

    /** 다른 트랜잭션이 커밋해야 하므로 테스트 트랜잭션을 끈다. 남은 행은 다음 setUp이 지운다. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void 이미_읽은_재고도_잠글_때는_그_사이_커밋된_최신_수량을_읽는다() {
        insertStock("SEOUL", "KB-87", 100);

        new TransactionTemplate(transactionManager).executeWithoutResult(status -> {
            assertThat(stockAdapter.findById(SEOUL_KEYBOARD).orElseThrow().onHand())
                    .isEqualTo(new Quantity(100));
            CompletableFuture.runAsync(() -> jdbcTemplate.update("UPDATE stock SET on_hand = 60")).join();

            assertThat(stockAdapter.findByIdForUpdate(SEOUL_KEYBOARD).orElseThrow().onHand())
                    .isEqualTo(new Quantity(60));
        });
    }

    @Test
    void 저장한_이동을_대소문자까지_같은_멱등키로만_찾는다() {
        StockTransfer transfer = transfer("Key-1");
        transferAdapter.save(transfer);
        flushAndClear();

        assertThat(transferAdapter.findByIdempotencyKey(new IdempotencyKey("Key-1"))).contains(transfer);
        assertThat(transferAdapter.findByIdempotencyKey(new IdempotencyKey("key-1"))).isEmpty();
    }

    @Test
    void 같은_멱등키를_두_번_저장하면_도메인_예외로_알린다() {
        transferAdapter.save(transfer("Key-1"));

        assertThatThrownBy(() -> transferAdapter.save(transfer("Key-1")))
                .isInstanceOf(IdempotencyKeyConflictException.class);
    }

    @Test
    void 멱등키와_상관없는_제약_위반은_멱등키_충돌로_바꾸지_않는다() {
        StockTransfer toUnknownWarehouse = new StockTransfer(StockTransferId.generate(),
                new IdempotencyKey("Key-1"), KEYBOARD, SEOUL, new WarehouseId("NOWHERE"),
                new Quantity(1), Instant.EPOCH);

        assertThatThrownBy(() -> transferAdapter.save(toUnknownWarehouse))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void 도메인을_거치지_않은_음수_재고는_DB가_막는다() {
        assertThatThrownBy(() -> insertStock("SEOUL", "KB-87", -1))
                .hasMessageContaining("ck_stock_on_hand");
    }

    @Test
    void 재고_목록은_창고_이름을_붙여_SKU_순서로_나눠_조회한다() {
        insertStock("SEOUL", "MS-01", 5);
        insertStock("SEOUL", "KB-87", 100);
        insertStock("SEOUL", "MN-27", 7);
        insertStock("BUSAN", "KB-87", 1);

        assertThat(stockAdapter.loadSummaries(SEOUL, "", 2)).containsExactly(
                new StockSummary("SEOUL", "서울 센터", "KB-87", 100),
                new StockSummary("SEOUL", "서울 센터", "MN-27", 7));
        assertThat(stockAdapter.loadSummaries(SEOUL, "MN-27", 2)).containsExactly(
                new StockSummary("SEOUL", "서울 센터", "MS-01", 5));
    }

    private void insertStock(String warehouseId, String sku, long onHand) {
        jdbcTemplate.update("INSERT INTO stock (warehouse_id, sku, on_hand) VALUES (?, ?, ?)",
                warehouseId, sku, onHand);
    }

    private StockTransfer transfer(String key) {
        return new StockTransfer(StockTransferId.generate(), new IdempotencyKey(key), KEYBOARD, SEOUL, BUSAN,
                new Quantity(30), Instant.parse("2026-01-02T03:04:05.123456Z"));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
