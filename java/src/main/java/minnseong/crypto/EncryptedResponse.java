package minnseong.crypto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class EncryptedResponse {
    private String encData;
    private String encryptedAesKey;
}
