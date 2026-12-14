package minnseong.designpattern.builder.service;

import minnseong.designpattern.builder.model.Coupon;

public interface CouponValidator {
    boolean validate(Coupon coupon);
}
