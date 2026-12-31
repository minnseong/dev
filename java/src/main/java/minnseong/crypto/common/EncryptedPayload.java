package minnseong.crypto.common;

/**
 * @param encData         AES 키로 암호화한 원래 응답 (JWE compact)
 * @param encryptedAesKey 클라이언트의 RSA 공개키로 암호화한 AES 키 (Base64)
 */
public record EncryptedPayload(String encData, String encryptedAesKey) {
}
