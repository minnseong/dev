package minnseong.crypto.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 실행될 컨트롤러에 {@link Encrypted}가 있는지 확인하고 암호화 대상으로 표시한다.
 * 공개키가 없거나 잘못되면 컨트롤러를 실행하기 전에 400으로 막는다.
 */
public class EncryptionInterceptor implements HandlerInterceptor {

    static final String PUBLIC_KEY_HEADER = "X-RSA-Public-Key";
    /** 이 값이 있으면 암호화 대상이다. Filter가 읽는다. */
    static final String PUBLIC_KEY_ATTRIBUTE = EncryptionInterceptor.class.getName() + ".PUBLIC_KEY";

    private static final int MIN_KEY_BITS = 2048;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod method) || !isEncrypted(method)) {
            return true;
        }
        try {
            request.setAttribute(PUBLIC_KEY_ATTRIBUTE, parsePublicKey(request.getHeader(PUBLIC_KEY_HEADER)));
            return true;
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, PUBLIC_KEY_HEADER + " 헤더가 없거나 잘못됨");
            return false;
        }
    }

    private boolean isEncrypted(HandlerMethod method) {
        return method.hasMethodAnnotation(Encrypted.class)
                || AnnotatedElementUtils.hasAnnotation(method.getBeanType(), Encrypted.class);
    }

    private PublicKey parsePublicKey(String base64) throws GeneralSecurityException {
        if (base64 == null) {
            throw new IllegalArgumentException("공개키 없음");
        }
        byte[] der = Base64.getDecoder().decode(base64);
        RSAPublicKey key = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        if (key.getModulus().bitLength() < MIN_KEY_BITS) {
            throw new IllegalArgumentException("RSA 키가 너무 짧음");
        }
        return key;
    }
}
