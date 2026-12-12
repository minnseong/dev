package minnseong.core.designpattern.builder.service;

import minnseong.core.designpattern.builder.model.Coupon;

public interface CouponApplier {
    long apply(Coupon coupon, long orderAmount);
}
