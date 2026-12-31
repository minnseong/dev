package minnseong.crypto.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * JSON 응답 본문을 암호화할 API에 붙인다. 클래스에 붙이면 그 컨트롤러의 모든 API에 적용된다.
 * 반환 타입은 자유롭지만(ModelAndView("jsonView"), VO, ResponseEntity 등) 응답은 JSON이어야 한다.
 */
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Encrypted {
}
