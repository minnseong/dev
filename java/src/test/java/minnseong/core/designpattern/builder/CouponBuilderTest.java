package minnseong.core.designpattern.builder;

import minnseong.core.designpattern.builder.model.Coupon;
import minnseong.core.designpattern.builder.model.DiscountType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Coupon.Builder")
class CouponBuilderTest {

    @Test
    @DisplayName("필수 필드가 모두 있으면 Coupon이 생성된다")
    void buildSuccess() {
        Coupon coupon = Coupon.builder()
                .code("SAVE5000")
                .discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(5_000)
                .minOrderAmount(20_000)
                .expiresAt(LocalDate.now().plusDays(30))
                .build();

        assertEquals("SAVE5000", coupon.getCode());
        assertEquals(DiscountType.FIXED_AMOUNT, coupon.getDiscountType());
        assertEquals(5_000, coupon.getDiscountValue());
        assertEquals(20_000, coupon.getMinOrderAmount());
    }

    @Test
    @DisplayName("discountType 기본값은 FIXED_AMOUNT다")
    void defaultDiscountType() {
        Coupon coupon = Coupon.builder()
                .code("TEST")
                .discountValue(1_000)
                .build();

        assertEquals(DiscountType.FIXED_AMOUNT, coupon.getDiscountType());
    }

    @Test
    @DisplayName("expiresAt 기본값은 오늘로부터 한 달 뒤다")
    void defaultExpiresAt() {
        Coupon coupon = Coupon.builder()
                .code("TEST")
                .discountValue(1_000)
                .build();

        assertEquals(LocalDate.now().plusMonths(1), coupon.getExpiresAt());
    }

    @Test
    @DisplayName("code가 null이면 예외가 발생한다")
    void nullCodeThrows() {
        assertThrows(IllegalStateException.class, () ->
                Coupon.builder()
                        .discountValue(1_000)
                        .build()
        );
    }

    @Test
    @DisplayName("code가 공백이면 예외가 발생한다")
    void blankCodeThrows() {
        assertThrows(IllegalStateException.class, () ->
                Coupon.builder()
                        .code("   ")
                        .discountValue(1_000)
                        .build()
        );
    }

    @Test
    @DisplayName("discountValue가 0이면 예외가 발생한다")
    void zeroDiscountValueThrows() {
        assertThrows(IllegalStateException.class, () ->
                Coupon.builder()
                        .code("TEST")
                        .discountValue(0)
                        .build()
        );
    }

    @Test
    @DisplayName("discountValue가 음수이면 예외가 발생한다")
    void negativeDiscountValueThrows() {
        assertThrows(IllegalStateException.class, () ->
                Coupon.builder()
                        .code("TEST")
                        .discountValue(-1_000)
                        .build()
        );
    }

    @Test
    @DisplayName("PERCENTAGE 타입에서 discountValue가 100을 초과하면 예외가 발생한다")
    void percentageOver100Throws() {
        assertThrows(IllegalStateException.class, () ->
                Coupon.builder()
                        .code("TEST")
                        .discountType(DiscountType.PERCENTAGE)
                        .discountValue(101)
                        .build()
        );
    }

    @Test
    @DisplayName("PERCENTAGE 타입에서 discountValue가 100이면 생성된다")
    void percentage100BuildSuccess() {
        assertDoesNotThrow(() ->
                Coupon.builder()
                        .code("TEST")
                        .discountType(DiscountType.PERCENTAGE)
                        .discountValue(100)
                        .build()
        );
    }
}
