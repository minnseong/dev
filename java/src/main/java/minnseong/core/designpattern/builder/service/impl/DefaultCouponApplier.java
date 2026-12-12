package minnseong.core.designpattern.builder.service.impl;

import minnseong.core.designpattern.builder.model.Coupon;
import minnseong.core.designpattern.builder.service.CouponApplier;

public class DefaultCouponApplier implements CouponApplier {

    @Override
    public long apply(Coupon coupon, long orderAmount) {
        if (orderAmount < coupon.getMinOrderAmount()) {
            System.out.printf("[Apply] SKIP — order %d is below minimum %d%n",
                    orderAmount, coupon.getMinOrderAmount());
            return orderAmount;
        }

        long discountedAmount = switch (coupon.getDiscountType()) {
            case PERCENTAGE -> orderAmount - (orderAmount * coupon.getDiscountValue() / 100);
            case FIXED_AMOUNT -> Math.max(0, orderAmount - coupon.getDiscountValue());
        };

        System.out.printf("[Apply] coupon '%s' applied: %d → %d%n",
                coupon.getCode(), orderAmount, discountedAmount);
        return discountedAmount;
    }
}
