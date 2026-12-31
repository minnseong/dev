package minnseong.crypto.common;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.DirectEncrypter;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

/** 응답마다 AES-256 키를 새로 만들어 본문을 암호화하고, 그 키를 RSA-OAEP로 암호화한다. */
public class RsaAesResponseEncryptor implements ResponseEncryptor {

    // Web Crypto의 RSA-OAEP { hash: 'SHA-256' }와 같은 설정
    private static final OAEPParameterSpec OAEP_SHA256 = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    @Override
    public EncryptedPayload encrypt(PublicKey publicKey, byte[] json) {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(256);
            SecretKey aesKey = keyGenerator.generateKey();
            return new EncryptedPayload(encryptJson(aesKey, json), encryptAesKey(publicKey, aesKey));
        } catch (GeneralSecurityException | JOSEException e) {
            throw new IllegalStateException("응답 암호화 실패", e);
        }
    }

    private String encryptJson(SecretKey aesKey, byte[] json) throws JOSEException {
        JWEObject jwe = new JWEObject(new JWEHeader(JWEAlgorithm.DIR, EncryptionMethod.A256GCM), new Payload(json));
        jwe.encrypt(new DirectEncrypter(aesKey));
        return jwe.serialize();
    }

    private String encryptAesKey(PublicKey publicKey, SecretKey aesKey) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey, OAEP_SHA256);
        return Base64.getEncoder().encodeToString(cipher.doFinal(aesKey.getEncoded()));
    }
}
