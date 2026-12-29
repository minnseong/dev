package minnseong.crypto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CryptoRequest extends EncryptedRequest {
    private String userId;
}
