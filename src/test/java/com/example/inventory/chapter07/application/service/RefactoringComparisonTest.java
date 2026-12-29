package com.example.inventory.chapter07.application.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter07.application.port.out.SaveCountedStockPort;
import com.example.inventory.chapter07.domain.CountedStock;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * 두 테스트를 다른 구현으로 다시 돌려 무엇이 깨지는지 본다.
 * 결과가 같은 리팩터링에는 통과하고, 진짜 버그에는 실패해야 좋은 테스트다.
 */
class RefactoringComparisonTest {

    @ParameterizedTest
    @MethodSource("fakeTests")
    void 결과가_같은_리팩터링에_페이크_테스트는_깨지지_않는다(Consumer<StockCountWithFakeTest> test) {
        StockCountWithFakeTest target = new StockCountWithFakeTest();
        target.factory = BulkStockCountService::new;

        assertThatCode(() -> test.accept(target)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @MethodSource("mockitoTests")
    void 결과가_같은_리팩터링인데_Mockito_테스트는_깨진다(Consumer<StockCountWithMockitoTest> test) {
        StockCountWithMockitoTest target = new StockCountWithMockitoTest();
        target.factory = BulkStockCountService::new;

        // 새로 부르는 findAllByIdForUpdate는 준비해 두지 않아 빈 목록을 준다. 그래서 있는 KB-87도 없다고 나온다.
        assertThatThrownBy(() -> test.accept(target)).hasMessageContaining("KB-87");
    }

    @Test
    void 저장을_빠뜨린_버그는_두_테스트가_모두_잡는다() {
        ServiceFactory forgetsToSave = (loadPort, savePort) ->
                new OneByOneStockCountService(loadPort, new IgnoringSavePort());
        StockCountWithFakeTest fake = new StockCountWithFakeTest();
        fake.factory = forgetsToSave;
        StockCountWithMockitoTest mockito = new StockCountWithMockitoTest();
        mockito.factory = forgetsToSave;

        assertThatThrownBy(fake::차이가_작으면_센_수량으로_고친다).isInstanceOf(AssertionError.class);
        assertThatThrownBy(mockito::차이가_작으면_센_수량으로_고친다).isInstanceOf(AssertionError.class);
    }

    static Stream<Named<Consumer<StockCountWithFakeTest>>> fakeTests() {
        return Stream.of(
                Named.of("작은 차이", StockCountWithFakeTest::차이가_작으면_센_수량으로_고친다),
                Named.of("큰 차이", StockCountWithFakeTest::차이가_큰_SKU는_그대로_두고_나머지만_고친다),
                Named.of("없는 SKU", StockCountWithFakeTest::취급하지_않는_SKU가_섞이면_아무것도_고치지_않는다));
    }

    static Stream<Named<Consumer<StockCountWithMockitoTest>>> mockitoTests() {
        return Stream.of(
                Named.of("작은 차이", StockCountWithMockitoTest::차이가_작으면_센_수량으로_고친다),
                Named.of("큰 차이", StockCountWithMockitoTest::차이가_큰_SKU는_그대로_두고_나머지만_고친다),
                Named.of("없는 SKU", StockCountWithMockitoTest::취급하지_않는_SKU가_섞이면_아무것도_고치지_않는다));
    }

    private static final class IgnoringSavePort implements SaveCountedStockPort {

        @Override
        public void save(CountedStock stock) {
        }

        @Override
        public void saveAll(List<CountedStock> stocks) {
        }
    }
}
