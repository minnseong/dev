package minnseong.crypto;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class EncryptionAspect {

    private final CryptoService cryptoService;

    public EncryptionAspect(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @Around("@annotation(minnseong.crypto.EncryptedApi)")
    public Object encrypt(ProceedingJoinPoint pjp) throws Throwable {
        String rsaPublicKey = Arrays.stream(pjp.getArgs())
                .filter(arg -> arg instanceof EncryptedRequest)
                .map(arg -> ((EncryptedRequest) arg).getRsaPublicKey())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("EncryptedRequest 파라미터 없음"));

        Object result = pjp.proceed();

        return cryptoService.encryptResponse(rsaPublicKey, result);
    }
}
