package minnseong.crypto;

import lombok.Getter;

@Getter
public abstract class EncryptedRequest {
    private String rsaPublicKey;
}
