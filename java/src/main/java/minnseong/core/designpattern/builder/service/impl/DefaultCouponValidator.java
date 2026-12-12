package minnseong.core.designpattern.builder.service.impl;

import minnseong.core.designpattern.builder.model.Coupon;
import minnseong.core.designpattern.builder.service.CouponValidator;

import java.time.LocalDate;

public class DefaultCouponValidator implements CouponValidator {

    @Override
    public boolean validate(Coupon coupon) {
        if (coupon.getExpiresAt().isBefore(LocalDate.now())) {
            System.out.printf("[Validate] FAIL — coupon '%s' has expired (%s)%n",
                    coupon.getCode(), coupon.getExpiresAt());
            return false;
        }
        System.out.printf("[Validate] OK — coupon '%s' is valid%n", coupon.getCode());
        return true;
    }
}
