package minnseong.core.designpattern.builder.model;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Coupon {

    private final String code;
    private final DiscountType discountType;
    private final int discountValue;
    private final long minOrderAmount;
    private final LocalDate expiresAt;

    private Coupon(Builder builder) {
        this.code = builder.code;
        this.discountType = builder.discountType;
        this.discountValue = builder.discountValue;
        this.minOrderAmount = builder.minOrderAmount;
        this.expiresAt = builder.expiresAt;
    }

    @Override
    public String toString() {
        return String.format("Coupon{code='%s', type=%s, value=%d, minOrder=%d, expiresAt=%s}",
                code, discountType, discountValue, minOrderAmount, expiresAt);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String code;
        private DiscountType discountType = DiscountType.FIXED_AMOUNT;
        private int discountValue = 0;
        private long minOrderAmount = 0;
        private LocalDate expiresAt = LocalDate.now().plusMonths(1);

        private Builder() {}

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder discountType(DiscountType discountType) {
            this.discountType = discountType;
            return this;
        }

        public Builder discountValue(int discountValue) {
            this.discountValue = discountValue;
            return this;
        }

        public Builder minOrderAmount(long minOrderAmount) {
            this.minOrderAmount = minOrderAmount;
            return this;
        }

        public Builder expiresAt(LocalDate expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public Coupon build() {
            if (code == null || code.isBlank()) {
                throw new IllegalStateException("Coupon code must not be blank");
            }
            if (discountValue <= 0) {
                throw new IllegalStateException("Discount value must be greater than 0");
            }
            if (discountType == DiscountType.PERCENTAGE && discountValue > 100) {
                throw new IllegalStateException("Percentage discount cannot exceed 100");
            }
            return new Coupon(this);
        }
    }
}
