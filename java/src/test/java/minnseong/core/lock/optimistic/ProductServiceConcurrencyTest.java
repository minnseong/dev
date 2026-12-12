package minnseong.core.lock.optimistic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ProductServiceConcurrencyTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final int    THREAD_COUNT  = 1000;
    private static final int    INITIAL_STOCK = 1000;
    private static final Long   PRODUCT_ID    = 1L;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update(
                "UPDATE product SET stock = ?, lt_ch_dtti = NOW() WHERE id = ?",
                INITIAL_STOCK,
                PRODUCT_ID
        );
    }

    @Test
    void concurrentDecreaseStock_shouldMaintainDataIntegrity() throws InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);

        AtomicInteger successCount           = new AtomicInteger(0);
        AtomicInteger optimisticLockFailCount = new AtomicInteger(0);
        AtomicInteger insufficientStockCount  = new AtomicInteger(0);

        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    startGate.await();

                    productService.decreaseStock(PRODUCT_ID, 1);
                    successCount.incrementAndGet();

                } catch (OptimisticLockException e) {
                    optimisticLockFailCount.incrementAndGet();
                } catch (IllegalStateException e) {
                    insufficientStockCount.incrementAndGet();    // stock ran out
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startGate.countDown();
        boolean finished = doneLatch.await(60, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(finished)
                .as("All threads should complete within 60 seconds")
                .isTrue();

        Product finalProduct = productMapper.findById(PRODUCT_ID);
        int finalStock = finalProduct.getStock();

        System.out.printf("""
                === Concurrency Test Result ===
                Initial stock          : %d
                Threads                : %d
                Success                : %d
                OptimisticLockException: %d
                InsufficientStock      : %d
                Final stock            : %d
                ===============================%n""",
                INITIAL_STOCK, THREAD_COUNT,
                successCount.get(), optimisticLockFailCount.get(),
                insufficientStockCount.get(), finalStock);

        assertThat(finalStock)
                .as("Stock must not go negative (oversell guard)")
                .isNotNegative();

        assertThat(finalStock)
                .as("finalStock must equal INITIAL_STOCK - successCount")
                .isEqualTo(INITIAL_STOCK - successCount.get());

        assertThat(successCount.get() + optimisticLockFailCount.get() + insufficientStockCount.get())
                .as("Every thread must end in exactly one outcome")
                .isEqualTo(THREAD_COUNT);
    }
}
