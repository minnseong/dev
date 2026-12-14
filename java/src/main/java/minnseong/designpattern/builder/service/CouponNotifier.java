package minnseong.designpattern.builder.service;

import minnseong.designpattern.builder.model.Coupon;

public interface CouponNotifier {
    void notify(Coupon coupon, long originalAmount, long discountedAmount);
}
