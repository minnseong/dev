package minnseong.core.designpattern.builder.service;

import minnseong.core.designpattern.builder.model.Coupon;

public interface CouponNotifier {
    void notify(Coupon coupon, long originalAmount, long discountedAmount);
}
