package minnseong.core.designpattern.builder.service;

import minnseong.core.designpattern.builder.model.Coupon;

public interface CouponValidator {
    boolean validate(Coupon coupon);
}
