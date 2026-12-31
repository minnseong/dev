package minnseong.crypto.common;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class EncryptionConfig implements WebMvcConfigurer {

    @Bean
    public ResponseEncryptor responseEncryptor() {
        return new RsaAesResponseEncryptor();
    }

    /** 가장 안쪽에 둔다. 압축 같은 다른 Filter보다 먼저 응답을 암호화해야 한다. */
    @Bean
    public FilterRegistrationBean<EncryptionFilter> encryptionFilter(ResponseEncryptor responseEncryptor) {
        FilterRegistrationBean<EncryptionFilter> registration =
                new FilterRegistrationBean<>(new EncryptionFilter(responseEncryptor));
        registration.setOrder(Ordered.LOWEST_PRECEDENCE);
        return registration;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new EncryptionInterceptor());
    }
}
