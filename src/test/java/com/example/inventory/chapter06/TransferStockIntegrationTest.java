package com.example.inventory.chapter06;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;

import com.example.inventory.chapter04.application.port.in.TransferStockCommand;
import com.example.inventory.chapter04.application.port.in.TransferStockResult;
import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter04.application.port.out.SaveStockPort;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter06.support.MySqlTestConfiguration;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/** 커밋과 롤백을 실제로 일으켜야 하므로 테스트에 {@code @Transactional}을 붙이지 않는다. */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("chapter06")
@Import(MySqlTestConfiguration.class)
@Timeout(60)
class TransferStockIntegrationTest {

    /** HikariCP의 기본 커넥션 수와 같다. */
    private static final int THREADS = 10;

    @Autowired
    private TransferStockUseCase transferStock;

    @MockitoSpyBean
    private SaveStockPort saveStockPort;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM stock_transfer");
        jdbcTemplate.update("DELETE FROM stock");
        jdbcTemplate.update("DELETE FROM warehouse");
        for (String warehouseId : List.of("A", "B", "C", "D")) {
            jdbcTemplate.update("INSERT INTO warehouse (id, name) VALUES (?, ?)", warehouseId, warehouseId + " 센터");
            jdbcTemplate.update("INSERT INTO stock (warehouse_id, sku, on_hand) VALUES (?, 'KB-87', 100)", warehouseId);
        }
    }

    @Test
    void 이동하면_두_재고와_이동_기록이_함께_커밋된다() {
        transferStock.transfer(command("key", "A", "B", 30));

        assertThat(onHand("A")).isEqualTo(70);
        assertThat(onHand("B")).isEqualTo(130);
        assertThat(transferCount()).isEqualTo(1);
    }

    @Test
    void 도착_재고_저장이_실패하면_이미_DB에_보낸_출고도_롤백된다() {
        doAnswer(invocation -> {
            // 롤백할 변경이 정말 있었는지 같은 트랜잭션에서 확인하고 실패시킨다.
            entityManager.flush();
            assertThat(onHand("A")).isEqualTo(70);
            throw new IllegalStateException("도착 재고 저장 실패");
        }).when(saveStockPort).save(argThat(
                stock -> stock != null && stock.id().warehouseId().equals(new WarehouseId("B"))));

        assertThatThrownBy(() -> transferStock.transfer(command("key", "A", "B", 30)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("도착 재고 저장 실패");

        assertThat(onHand("A")).isEqualTo(100);
        assertThat(onHand("B")).isEqualTo(100);
        assertThat(transferCount()).isZero();
    }

    @Test
    void 동시에_꺼내도_가진_수량만큼만_성공한다() throws Exception {
        // 재고 100에서 10씩 20번 요청하면 10번만 성공해야 한다.
        List<Outcome> outcomes = runTogether(IntStream.range(0, 20)
                .mapToObj(i -> command("key-" + i, "A", "B", 10))
                .toList());

        assertThat(outcomes).filteredOn(Outcome::succeeded).hasSize(10);
        assertThat(outcomes).filteredOn(outcome -> !outcome.succeeded())
                .extracting(Outcome::failure)
                .hasSize(10)
                .hasOnlyElementsOfType(InsufficientStockException.class);
        assertThat(onHand("A")).isZero();
        assertThat(onHand("B")).isEqualTo(200);
        assertThat(transferCount()).isEqualTo(10);
    }

    @Test
    void 반대_방향으로_동시에_이동해도_교착하지_않는다() throws Exception {
        List<TransferStockCommand> commands = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            commands.add(command("a-b-" + i, "A", "B", 1));
            commands.add(command("b-a-" + i, "B", "A", 1));
        }

        assertThat(runTogether(commands)).extracting(Outcome::failure).containsOnlyNulls();
        assertThat(onHand("A")).isEqualTo(100);
        assertThat(onHand("B")).isEqualTo(100);
    }

    @Test
    void 같은_요청이_동시에_와도_한_번만_이동하고_모두_같은_결과를_받는다() throws Exception {
        List<Outcome> outcomes = runTogether(IntStream.range(0, 20)
                .mapToObj(i -> command("same-key", "A", "B", 30))
                .toList());

        assertThat(outcomes).extracting(Outcome::failure).containsOnlyNulls();
        // 이동 ID뿐 아니라 이동 시각까지 같아야 한다.
        assertThat(outcomes).extracting(Outcome::result).containsOnly(outcomes.getFirst().result());
        assertThat(onHand("A")).isEqualTo(70);
        assertThat(onHand("B")).isEqualTo(130);
        assertThat(transferCount()).isEqualTo(1);
    }

    @Test
    void 서로_다른_재고에_같은_멱등키를_동시에_쓰면_하나만_성공한다() throws Exception {
        // 잠그는 행이 달라 락으로는 줄을 세우지 못한다. 유일 제약이 막아야 한다.
        List<Outcome> outcomes = runTogether(List.of(
                command("same-key", "A", "B", 10), command("same-key", "C", "D", 10)));

        assertThat(outcomes).filteredOn(Outcome::succeeded).hasSize(1);
        assertThat(outcomes).filteredOn(outcome -> !outcome.succeeded()).singleElement()
                .extracting(Outcome::failure).isInstanceOf(IdempotencyKeyConflictException.class);
        assertThat(onHand("A") + onHand("C")).isEqualTo(190);
        assertThat(onHand("B") + onHand("D")).isEqualTo(210);
        assertThat(transferCount()).isEqualTo(1);
    }

    private List<Outcome> runTogether(List<TransferStockCommand> commands) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            List<Future<TransferStockResult>> futures = new ArrayList<>();
            for (TransferStockCommand command : commands) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return transferStock.transfer(command);
                }));
            }
            start.countDown();

            List<Outcome> outcomes = new ArrayList<>();
            for (Future<TransferStockResult> future : futures) {
                try {
                    outcomes.add(new Outcome(future.get(), null));
                } catch (ExecutionException e) {
                    outcomes.add(new Outcome(null, e.getCause()));
                }
            }
            return outcomes;
        }
    }

    private record Outcome(TransferStockResult result, Throwable failure) {

        boolean succeeded() {
            return failure == null;
        }
    }

    private static TransferStockCommand command(String key, String from, String to, long quantity) {
        return new TransferStockCommand(new IdempotencyKey(key), new Sku("KB-87"),
                new WarehouseId(from), new WarehouseId(to), new Quantity(quantity));
    }

    private long onHand(String warehouseId) {
        return jdbcTemplate.queryForObject(
                "SELECT on_hand FROM stock WHERE warehouse_id = ?", Long.class, warehouseId);
    }

    private long transferCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM stock_transfer", Long.class);
    }
}
