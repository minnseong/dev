# 응답 암호화 공통 모듈

`@Encrypted`를 붙인 API의 JSON 응답을 RSA + AES(JWE)로 암호화한다.

## 역할

| 구성 | 하는 일 |
|---|---|
| `@Encrypted` | 암호화할 API를 표시한다 |
| `EncryptionInterceptor` | 컨트롤러 실행 전에 `@Encrypted`를 확인하고 대상으로 표시한다. 공개키가 없거나 잘못되면 400 |
| `EncryptionFilter` | 표시된 요청의 완성된 JSON 응답을 암호화한다 |
| `ResponseEncryptor` | 암호화 방식. 바꿀 때는 구현체만 새로 등록한다 |

Interceptor는 실행될 컨트롤러를 알지만 응답 본문을 바꾸기 어렵고, Filter는 그 반대라서 둘을 함께 쓴다.

## 개발자가 지킬 규칙

1. 암호화할 API에 `@Encrypted`를 붙인다.
2. 그 API는 JSON으로 응답한다. JSON이 아니면 평문 대신 500이 나간다.

반환 타입은 자유롭다. `ModelAndView("jsonView")`, VO, `ResponseEntity`를 모두 쓸 수 있다.

## 클라이언트

- 요청 헤더 `X-RSA-Public-Key`에 RSA 공개키(SPKI, Base64, 2048비트 이상)를 보낸다.
- 응답 `{ encData, encryptedAesKey }`를 복호화한다. 예시는 `index.jsp`의 `callEncrypted()`에 있다.

## 주의할 점

- `@Encrypted`를 빠뜨린 API는 평문으로 나간다. 개인정보 API 목록과 비교하는 테스트를 두는 것이 좋다.
- 처리하지 못한 예외의 기본 오류 응답은 암호화되지 않는다. `@ExceptionHandler`의 JSON 응답은 암호화된다.
- 공개키의 주인을 확인하지 않으므로 HTTPS가 필요하다.
- 공개키 헤더를 보낸 요청은 응답을 메모리에 모은다. 큰 파일을 받을 때는 헤더를 보내지 않는다.
- Spring 5 이하에서는 `jakarta.servlet`을 `javax.servlet`으로 바꾼다.

## 실행

`CryptoApplication`을 실행하고 http://localhost:8081/crypto 를 연다.
