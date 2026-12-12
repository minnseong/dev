package minnseong.coupon.api.coupon.service;

import minnseong.coupon.api.coupon.domain.Coupon;
import minnseong.coupon.api.coupon.domain.CouponRepository;
import minnseong.coupon.api.coupon.exception.CouponDuplicateApplyException;
import minnseong.coupon.api.coupon.exception.CouponSoldOutException;
import minnseong.coupon.api.producer.CouponCreateProducer;
import minnseong.coupon.api.producer.request.CouponCreateSendRequest;
import minnseong.coupon.api.coupon.service.vo.CouponVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponCreateProducer couponCreateProducer;
    private final CouponRedisOperation couponRedisOperation;

    public void apply(Long userId, Long couponId) {

        CouponVO couponVO = CouponVO.of(couponId, userId);
        Coupon coupon = couponRepository.findById(couponId).orElseThrow();

        checkCouponDuplicateApply(couponVO);
        checkCouponSoldOut(couponVO, coupon.getMaxCount());

        couponCreateProducer.create(CouponCreateSendRequest.of(userId, couponId));
    }

    private void checkCouponSoldOut(CouponVO couponVO, int maxCount) {
        Long count = couponRedisOperation.incr(couponVO);

        if (count > maxCount) {
            throw new CouponSoldOutException();
        }
    }

    private void checkCouponDuplicateApply(CouponVO couponVO) {
        Long apply = couponRedisOperation.addSet(couponVO);

        if (apply != 1) {
            throw new CouponDuplicateApplyException();
        }
    }

}
