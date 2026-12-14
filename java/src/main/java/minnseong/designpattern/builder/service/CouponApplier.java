package minnseong.designpattern.builder.service;

import minnseong.designpattern.builder.model.Coupon;

public interface CouponApplier {
    long apply(Coupon coupon, long orderAmount);
}
