package minnseong.core.designpattern.builder;

import minnseong.core.designpattern.builder.model.Coupon;
import minnseong.core.designpattern.builder.model.DiscountType;
import minnseong.core.designpattern.builder.processor.CouponProcessor;
import minnseong.core.designpattern.builder.processor.CouponProcessorBuilder;
import minnseong.core.designpattern.builder.service.impl.DefaultCouponApplier;
import minnseong.core.designpattern.builder.service.impl.DefaultCouponNotifier;
import minnseong.core.designpattern.builder.service.impl.DefaultCouponValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CouponProcessorBuilder")
class CouponProcessorBuilderTest {

    private CouponProcessorBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new CouponProcessorBuilder()
                .validate(new DefaultCouponValidator())
                .apply(new DefaultCouponApplier())
                .notify(new DefaultCouponNotifier());
    }

    @Nested
    @DisplayName("build()")
    class Build {

        @Test
        @DisplayName("validator가 없으면 예외가 발생한다")
        void missingValidatorThrows() {
            assertThrows(IllegalStateException.class, () ->
                    new CouponProcessorBuilder()
                            .apply(new DefaultCouponApplier())
                            .notify(new DefaultCouponNotifier())
                            .build()
            );
        }

        @Test
        @DisplayName("applier가 없으면 예외가 발생한다")
        void missingApplierThrows() {
            assertThrows(IllegalStateException.class, () ->
                    new CouponProcessorBuilder()
                            .validate(new DefaultCouponValidator())
                            .notify(new DefaultCouponNotifier())
                            .build()
            );
        }

        @Test
        @DisplayName("notifier가 없으면 예외가 발생한다")
        void missingNotifierThrows() {
            assertThrows(IllegalStateException.class, () ->
                    new CouponProcessorBuilder()
                            .validate(new DefaultCouponValidator())
                            .apply(new DefaultCouponApplier())
                            .build()
            );
        }

        @Test
        @DisplayName("세 의존성이 모두 있으면 CouponProcessor가 반환된다")
        void buildSuccess() {
            assertInstanceOf(CouponProcessor.class, builder.build());
        }
    }

    @Nested
    @DisplayName("서비스 조립 검증")
    class ServiceWiring {

        private final Coupon coupon = Coupon.builder()
                .code("TEST")
                .discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(1_000)
                .expiresAt(LocalDate.now().plusDays(30))
                .build();

        @Test
        @DisplayName("주입한 validator가 false를 반환하면 apply와 notify가 호출되지 않는다")
        void validatorFalseSkipsApplyAndNotify() {
            boolean[] applierCalled = {false};
            boolean[] notifierCalled = {false};

            CouponProcessor processor = new CouponProcessorBuilder()
                    .validate(c -> false)
                    .apply((c, amount) -> { applierCalled[0] = true; return amount; })
                    .notify((c, original, discounted) -> notifierCalled[0] = true)
                    .build();

            processor.execute(coupon, 50_000L);

            assertFalse(applierCalled[0]);
            assertFalse(notifierCalled[0]);
        }

        @Test
        @DisplayName("주입한 applier의 반환값이 결과로 사용된다")
        void applierReturnValueIsUsedAsResult() {
            CouponProcessor processor = new CouponProcessorBuilder()
                    .validate(c -> true)
                    .apply((c, amount) -> 99_999L)
                    .notify((c, original, discounted) -> {})
                    .build();

            long result = processor.execute(coupon, 50_000L);

            assertEquals(99_999L, result);
        }

        @Test
        @DisplayName("주입한 notifier가 할인 전·후 금액을 전달받아 호출된다")
        void notifierReceivesOriginalAndDiscountedAmount() {
            long[] capturedOriginal = {0};
            long[] capturedDiscounted = {0};

            CouponProcessor processor = new CouponProcessorBuilder()
                    .validate(c -> true)
                    .apply((c, amount) -> amount - 5_000L)
                    .notify((c, original, discounted) -> {
                        capturedOriginal[0] = original;
                        capturedDiscounted[0] = discounted;
                    })
                    .build();

            processor.execute(coupon, 50_000L);

            assertEquals(50_000L, capturedOriginal[0]);
            assertEquals(45_000L, capturedDiscounted[0]);
        }
    }

    @Nested
    @DisplayName("execute()")
    class Execute {

        @Test
        @DisplayName("FIXED_AMOUNT 쿠폰은 정액을 차감한다")
        void fixedAmountDiscount() {
            Coupon coupon = Coupon.builder()
                    .code("SAVE5000")
                    .discountType(DiscountType.FIXED_AMOUNT)
                    .discountValue(5_000)
                    .minOrderAmount(20_000)
                    .expiresAt(LocalDate.now().plusDays(30))
                    .build();

            long result = builder.build().execute(coupon, 50_000L);

            assertEquals(45_000L, result);
        }

        @Test
        @DisplayName("PERCENTAGE 쿠폰은 비율만큼 차감한다")
        void percentageDiscount() {
            Coupon coupon = Coupon.builder()
                    .code("SUMMER10")
                    .discountType(DiscountType.PERCENTAGE)
                    .discountValue(10)
                    .minOrderAmount(10_000)
                    .expiresAt(LocalDate.now().plusDays(7))
                    .build();

            long result = builder.build().execute(coupon, 100_000L);

            assertEquals(90_000L, result);
        }

        @Test
        @DisplayName("만료된 쿠폰은 원래 금액을 그대로 반환한다")
        void expiredCouponReturnsOriginalAmount() {
            Coupon coupon = Coupon.builder()
                    .code("OLD2023")
                    .discountType(DiscountType.FIXED_AMOUNT)
                    .discountValue(1_000)
                    .expiresAt(LocalDate.of(2023, 1, 1))
                    .build();

            long orderAmount = 30_000L;
            long result = builder.build().execute(coupon, orderAmount);

            assertEquals(orderAmount, result);
        }

        @Test
        @DisplayName("주문 금액이 최소 금액 미달이면 원래 금액을 그대로 반환한다")
        void belowMinOrderAmountReturnsOriginalAmount() {
            Coupon coupon = Coupon.builder()
                    .code("BIG20")
                    .discountType(DiscountType.FIXED_AMOUNT)
                    .discountValue(20_000)
                    .minOrderAmount(50_000)
                    .expiresAt(LocalDate.now().plusDays(10))
                    .build();

            long orderAmount = 30_000L;
            long result = builder.build().execute(coupon, orderAmount);

            assertEquals(orderAmount, result);
        }
    }
}
