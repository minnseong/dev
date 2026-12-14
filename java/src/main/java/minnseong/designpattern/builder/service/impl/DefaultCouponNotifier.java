package minnseong.designpattern.builder.service.impl;

import minnseong.designpattern.builder.model.Coupon;
import minnseong.designpattern.builder.service.CouponNotifier;

public class DefaultCouponNotifier implements CouponNotifier {

    @Override
    public void notify(Coupon coupon, long originalAmount, long discountedAmount) {
        long savedAmount = originalAmount - discountedAmount;
        System.out.printf("[Notify] coupon '%s' saved %d won (final amount: %d)%n",
                coupon.getCode(), savedAmount, discountedAmount);
    }
}
