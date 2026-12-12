## 설계 의도

### 왜 이 구조를 선택했는가

- 쿠폰은 생성 시 여러 필드(코드, 할인 타입, 할인 값, 최소 주문 금액, 만료일)가 필요하다. 생성자 인자가 많아질수록 순서 실수나 의미 파악이 어려워지므로 Builder 패턴으로 가독성과 안전성을 확보했다.
- 쿠폰 처리 파이프라인(검증 → 적용 → 알림)은 각 단계를 독립 역할로 분리하고, `CouponProcessorBuilder`로 조립하도록 설계했다. 이를 통해 단계별 구현체를 자유롭게 교체할 수 있다.
- `Coupon`(데이터)과 `CouponProcessor`(행위)를 분리해 각 클래스의 책임을 단일화했다.

### 핵심 결정 사항

- **`Coupon` private 생성자**: `new Coupon()` 직접 호출을 막고 `Coupon.builder()`를 유일한 진입점으로 강제한다.
- **`Coupon` 필드 전부 `final`**: 생성 이후 상태 변경 불가. 불변 객체로 사이드 이펙트를 방지한다.
- **유효성 검사를 `build()` 안에 위치**: 불완전한 `Coupon` 객체가 생성되는 시점 자체를 차단한다.
- **`CouponProcessor` 생성자를 package-private으로**: `CouponProcessorBuilder`만 `CouponProcessor`를 생성할 수 있도록 제한한다. 외부에서 의존성 없이 프로세서를 만드는 상황을 막는다.
- **`CouponProcessorBuilder`가 interface 타입(`CouponValidator`, `CouponApplier`, `CouponNotifier`)을 받음**: 구현체가 아닌 인터페이스에 의존하므로 `Default*` 구현체를 다른 구현체로 교체해도 빌더 코드는 변경되지 않는다.
- **인터페이스 명명을 명사형(`Validator`, `Applier`, `Notifier`)으로**: 동사형(`ValidateService`, `ApplyService`)보다 역할이 명확하게 드러나고 Java 컨벤션에 부합한다.
- **패키지 분리(`model/`, `service/`, `service/impl/`, `processor/`)**: 도메인 데이터, 행위 계약, 구현체, 조립 로직을 각각 분리해 의존 방향을 단방향으로 유지한다.

### 트레이드오프

- 장점:
  - 파이프라인 단계(검증/적용/알림)를 독립적으로 테스트하고 교체할 수 있다.
  - `Coupon`이 불변이므로 멀티스레드 환경에서 안전하다.
  - 빌더 체이닝으로 생성 코드의 의도가 명확히 드러난다.

- 단점/주의사항:
  - 파이프라인 단계가 3개뿐이고 모두 필수값이라면, 생성자 주입만으로도 충분하다. `CouponProcessorBuilder`는 선택적 파라미터가 늘거나 생성 로직이 복잡해질 때 진가를 발휘한다.
  - `CouponProcessor.execute()`는 항상 validate → apply → notify 순서로 고정된다. 순서를 동적으로 바꿔야 한다면 Chain of Responsibility 패턴을 고려해야 한다.
