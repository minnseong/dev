package minnseong.crypto.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.security.PublicKey;

/**
 * {@link EncryptionInterceptor}가 표시한 요청의 JSON 응답을 암호화한다.
 * 응답이 완성된 뒤에 처리하므로 컨트롤러가 무엇을 반환하는지는 상관없다.
 */
public class EncryptionFilter extends OncePerRequestFilter {

    private final ResponseEncryptor encryptor;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EncryptionFilter(ResponseEncryptor encryptor) {
        this.encryptor = encryptor;
    }

    /** 공개키 헤더가 없는 요청은 응답을 메모리에 모으지 않고 그대로 통과시킨다. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getHeader(EncryptionInterceptor.PUBLIC_KEY_HEADER) == null;
    }

    /** 비동기 응답(Callable, DeferredResult)은 결과가 나온 뒤의 dispatch에서 암호화한다. */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        ContentCachingResponseWrapper wrapper =
                WebUtils.getNativeResponse(response, ContentCachingResponseWrapper.class);
        if (wrapper == null) {
            wrapper = new ContentCachingResponseWrapper(response);
        }

        chain.doFilter(request, wrapper);

        if (isAsyncStarted(request)) {
            return;
        }
        PublicKey publicKey = (PublicKey) request.getAttribute(EncryptionInterceptor.PUBLIC_KEY_ATTRIBUTE);
        if (publicKey != null && wrapper.getContentSize() > 0) {
            if (!isJson(wrapper.getContentType())) {
                // 암호화할 수 없는 응답을 평문으로 내보내지 않는다
                logger.error("@Encrypted API가 JSON이 아닌 응답을 반환함: " + request.getRequestURI()
                        + " (" + wrapper.getContentType() + ")");
                wrapper.reset();
                wrapper.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }
            byte[] encrypted = objectMapper.writeValueAsBytes(
                    encryptor.encrypt(publicKey, wrapper.getContentAsByteArray()));
            wrapper.resetBuffer();
            wrapper.setContentType(MediaType.APPLICATION_JSON_VALUE);
            wrapper.getOutputStream().write(encrypted);
        }
        wrapper.copyBodyToResponse();
    }

    private boolean isJson(String contentType) {
        if (contentType == null) {
            return false;
        }
        MediaType type = MediaType.parseMediaType(contentType);
        return type.isCompatibleWith(MediaType.APPLICATION_JSON) || type.getSubtype().endsWith("+json");
    }
}
