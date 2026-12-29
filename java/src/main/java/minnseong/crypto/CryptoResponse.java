package minnseong.crypto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CryptoResponse {
    private String encData;
    private String encryptedAesKey;
}
