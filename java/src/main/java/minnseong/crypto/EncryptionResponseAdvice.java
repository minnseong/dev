package minnseong.crypto;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@RestControllerAdvice
public class EncryptionResponseAdvice implements ResponseBodyAdvice<Object> {

    private final CryptoService cryptoService;

    public EncryptionResponseAdvice(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return returnType.hasMethodAnnotation(EncryptedApi.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        String rsaPublicKey = EncryptionContext.get();
        try {
            return cryptoService.encryptResponse(rsaPublicKey, body);
        } catch (Exception e) {
            throw new RuntimeException("응답 암호화 실패", e);
        } finally {
            EncryptionContext.clear();
        }
    }
}
