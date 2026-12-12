package minnseong.coupon.api.user.domain.repository;

import minnseong.coupon.api.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

}
