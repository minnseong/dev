package minnseong.core.designpattern.builder.processor;

import minnseong.core.designpattern.builder.model.Coupon;
import minnseong.core.designpattern.builder.service.CouponApplier;
import minnseong.core.designpattern.builder.service.CouponNotifier;
import minnseong.core.designpattern.builder.service.CouponValidator;

public class CouponProcessor {

    private final CouponValidator validator;
    private final CouponApplier applier;
    private final CouponNotifier notifier;

    CouponProcessor(CouponValidator validator,
                    CouponApplier applier,
                    CouponNotifier notifier) {
        this.validator = validator;
        this.applier = applier;
        this.notifier = notifier;
    }

    public long execute(Coupon coupon, long orderAmount) {
        if (!validator.validate(coupon)) {
            return orderAmount;
        }
        long discountedAmount = applier.apply(coupon, orderAmount);
        notifier.notify(coupon, orderAmount, discountedAmount);
        return discountedAmount;
    }
}
