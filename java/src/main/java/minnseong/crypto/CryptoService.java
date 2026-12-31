package minnseong.crypto;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CryptoService {

    public Map<String, String> getPersonalData(String userId) {
        return Map.of(
                "name", "홍길동",
                "ssn", "900101-1234567",
                "phone", "010-1234-5678",
                "userId", userId
        );
    }
}
