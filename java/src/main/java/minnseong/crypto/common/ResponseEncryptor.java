package minnseong.crypto.common;

import java.security.PublicKey;

/** 암호화 방식의 확장 지점. 방식을 바꿀 때는 구현체만 새로 등록한다. */
public interface ResponseEncryptor {

    EncryptedPayload encrypt(PublicKey publicKey, byte[] json);
}
