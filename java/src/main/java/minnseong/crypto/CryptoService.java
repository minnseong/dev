package minnseong.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.crypto.DirectEncrypter;
import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

@Service
public class CryptoService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, String> getPersonalData(String userId) {
        return Map.of(
                "name", "홍길동",
                "ssn", "900101-1234567",
                "phone", "010-1234-5678",
                "userId", userId
        );
    }

    public EncryptedResponse encryptResponse(String rsaPublicKeyBase64, Object responseBody) throws Exception {
        PublicKey rsaPublicKey = decodeRsaPublicKey(rsaPublicKeyBase64);

        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(256);
        SecretKey aesKey = kg.generateKey();

        String payload = objectMapper.writeValueAsString(responseBody);

        CryptoResponse response = new CryptoResponse();
        response.setEncData(encryptJwe(aesKey, payload));
        response.setEncryptedAesKey(encryptAesKeyWithRsa(aesKey, rsaPublicKey));
        return response;
    }

    private PublicKey decodeRsaPublicKey(String base64PublicKey) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyBytes));
    }

    private String encryptJwe(SecretKey aesKey, String payload) throws Exception {
        DirectEncrypter encrypter = new DirectEncrypter(aesKey.getEncoded());
        JWEHeader header = new JWEHeader(JWEAlgorithm.DIR, EncryptionMethod.A256GCM);
        JWEObject jweObject = new JWEObject(header, new Payload(payload));
        jweObject.encrypt(encrypter);
        return jweObject.serialize();
    }

    // RSA-OAEP SHA-256/SHA-256 → Web Crypto RSA-OAEP { hash: 'SHA-256' } 와 동일
    private String encryptAesKeyWithRsa(SecretKey aesKey, PublicKey rsaPublicKey) throws Exception {
        OAEPParameterSpec spec = new OAEPParameterSpec(
                "SHA-256", "MGF1", new MGF1ParameterSpec("SHA-256"), PSource.PSpecified.DEFAULT);
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey, spec);
        byte[] encrypted = cipher.doFinal(aesKey.getEncoded());
        return Base64.getEncoder().encodeToString(encrypted);
    }
}
