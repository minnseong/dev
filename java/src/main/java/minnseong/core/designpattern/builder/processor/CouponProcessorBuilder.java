package minnseong.core.designpattern.builder.processor;

import minnseong.core.designpattern.builder.service.CouponApplier;
import minnseong.core.designpattern.builder.service.CouponNotifier;
import minnseong.core.designpattern.builder.service.CouponValidator;

public class CouponProcessorBuilder {

    private CouponValidator validator;
    private CouponApplier applier;
    private CouponNotifier notifier;

    public CouponProcessorBuilder validate(CouponValidator validator) {
        this.validator = validator;
        return this;
    }

    public CouponProcessorBuilder apply(CouponApplier applier) {
        this.applier = applier;
        return this;
    }

    public CouponProcessorBuilder notify(CouponNotifier notifier) {
        this.notifier = notifier;
        return this;
    }

    public CouponProcessor build() {
        if (validator == null) throw new IllegalStateException("validator is required");
        if (applier == null)   throw new IllegalStateException("applier is required");
        if (notifier == null)  throw new IllegalStateException("notifier is required");
        return new CouponProcessor(validator, applier, notifier);
    }
}
