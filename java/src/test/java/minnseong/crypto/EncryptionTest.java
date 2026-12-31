package minnseong.crypto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.crypto.DirectDecrypter;
import minnseong.crypto.common.Encrypted;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(classes = CryptoApplication.class)
@ActiveProfiles("crypto")
@AutoConfigureMockMvc
@Import(EncryptionTest.SampleController.class)
class EncryptionTest {

    private static final String KEY_HEADER = "X-RSA-Public-Key";
    private static KeyPair keyPair;
    private static String publicKey;

    @Autowired MockMvc mockMvc;
    @Autowired SampleController sampleController;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeAll
    static void createKeyPair() throws Exception {
        keyPair = createKeyPair(2048);
        publicKey = encode(keyPair);
    }

    @BeforeEach
    void reset() {
        sampleController.called = false;
    }

    @Test
    @DisplayName("ApiResponseVO 응답을 암호화한다")
    void apiResponse() throws Exception {
        JsonNode body = decrypt(mockMvc.perform(post("/crypto/api-response").header(KEY_HEADER, publicKey)
                .contentType(MediaType.APPLICATION_JSON).content("{\"userId\":\"user01\"}")).andReturn());

        assertThat(body.at("/code").asText()).isEqualTo("0000");
        assertThat(body.at("/data/name").asText()).isEqualTo("홍길동");
        assertThat(body.at("/data/userId").asText()).isEqualTo("user01");
    }

    @Test
    @DisplayName("ModelAndView(jsonView)에 담은 값을 모두 암호화한다")
    void modelAndView() throws Exception {
        JsonNode body = decrypt(getWithKey("/crypto/model-and-view?userId=user01"));

        assertThat(body.size()).isEqualTo(3);
        assertThat(body.at("/userId").asText()).isEqualTo("user01");
        assertThat(body.at("/name").asText()).isEqualTo("홍길동");
        assertThat(body.at("/phone").asText()).isEqualTo("010-1234-5678");
    }

    @Test
    @DisplayName("ResponseEntity의 상태 코드와 헤더는 그대로 두고 본문만 암호화한다")
    void responseEntity() throws Exception {
        MvcResult result = getWithKey("/sample/entity");

        assertThat(result.getResponse().getStatus()).isEqualTo(201);
        assertThat(result.getResponse().getHeader("X-Sample")).isEqualTo("1");
        assertThat(decrypt(result).at("/data").asText()).isEqualTo("secret");
    }

    @Test
    @DisplayName("비동기 응답도 암호화한다")
    void async() throws Exception {
        MvcResult started = getWithKey("/sample/async");
        MvcResult result = mockMvc.perform(asyncDispatch(started)).andReturn();

        assertThat(decrypt(result).at("/data").asText()).isEqualTo("secret");
    }

    @Test
    @DisplayName("ExceptionHandler의 JSON 응답도 암호화한다")
    void exceptionHandler() throws Exception {
        assertThat(decrypt(getWithKey("/sample/error")).at("/code").asText()).isEqualTo("9999");
    }

    @Test
    @DisplayName("@Encrypted가 없으면 공개키를 보내도 평문 그대로 나간다")
    void plain() throws Exception {
        for (MvcResult result : new MvcResult[]{
                getWithKey("/crypto/plain"), mockMvc.perform(get("/crypto/plain")).andReturn()}) {
            JsonNode body = json(result);
            assertThat(body.has("encData")).isFalse();
            assertThat(body.at("/code").asText()).isEqualTo("0000");
        }
    }

    @Test
    @DisplayName("JSON이 아닌 응답은 평문으로 내보내지 않고 500으로 막는다")
    void notJson() throws Exception {
        MockHttpServletResponse response = getWithKey("/sample/text").getResponse();

        assertThat(response.getStatus()).isEqualTo(500);
        assertThat(response.getContentAsString()).doesNotContain("secret");
    }

    @Test
    @DisplayName("공개키가 없거나 잘못되면 컨트롤러를 실행하지 않고 400을 반환한다")
    void invalidPublicKey() throws Exception {
        assertThat(mockMvc.perform(get("/sample/entity")).andReturn().getResponse().getStatus()).isEqualTo(400);
        for (String key : new String[]{"", "not-base64!", "AAAA", encode(createKeyPair(1024))}) {
            MvcResult result = mockMvc.perform(get("/sample/entity").header(KEY_HEADER, key)).andReturn();
            assertThat(result.getResponse().getStatus()).as("key=%s", key).isEqualTo(400);
        }
        assertThat(sampleController.called).isFalse();
    }

    private MvcResult getWithKey(String url) throws Exception {
        return mockMvc.perform(get(url).header(KEY_HEADER, publicKey)).andReturn();
    }

    private JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private JsonNode decrypt(MvcResult result) throws Exception {
        JsonNode payload = json(result);
        assertThat(payload.size()).isEqualTo(2);

        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate(), new OAEPParameterSpec(
                "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        byte[] aesKey = cipher.doFinal(Base64.getDecoder().decode(payload.get("encryptedAesKey").asText()));

        JWEObject jwe = JWEObject.parse(payload.get("encData").asText());
        jwe.decrypt(new DirectDecrypter(aesKey));
        return objectMapper.readTree(jwe.getPayload().toBytes());
    }

    private static KeyPair createKeyPair(int bits) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(bits);
        return generator.generateKeyPair();
    }

    private static String encode(KeyPair keyPair) {
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    @Encrypted
    @RestController
    static class SampleController {

        boolean called;

        @GetMapping("/sample/entity")
        ResponseEntity<ApiResponseVO> entity() {
            called = true;
            return ResponseEntity.status(201).header("X-Sample", "1").body(ApiResponseVO.success("secret"));
        }

        @GetMapping("/sample/async")
        Callable<ApiResponseVO> async() {
            return () -> ApiResponseVO.success("secret");
        }

        @GetMapping("/sample/error")
        ApiResponseVO error() {
            throw new IllegalStateException("업무 오류");
        }

        @GetMapping("/sample/text")
        String text() {
            return "secret";
        }

        @ExceptionHandler(IllegalStateException.class)
        ApiResponseVO handle(IllegalStateException e) {
            return new ApiResponseVO("9999", e.getMessage(), null);
        }
    }
}
