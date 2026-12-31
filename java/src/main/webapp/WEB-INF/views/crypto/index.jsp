<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>RSA + AES + JWE Demo</title>
</head>
<body>
<h2>RSA + AES + JWE 암호화 데모</h2>
<input type="text" id="userId" value="user01" placeholder="userId">
<button onclick="callApiResponse()">ApiResponseVO</button>
<button onclick="callModelAndView()">ModelAndView</button>
<button onclick="callPlain()">암호화 안 함</button>
<pre id="result"></pre>

<script>
    let keyPair = null;

    // 페이지 로드 시 RSA 키 쌍 생성
    (async () => {
        keyPair = await crypto.subtle.generateKey(
            { name: 'RSA-OAEP', modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]), hash: 'SHA-256' },
            true,
            ['encrypt', 'decrypt']
        );
        log('RSA 키 쌍 생성 완료');
    })();

    function callApiResponse() {
        return callEncrypted('/crypto/api-response', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId: userId() })
        });
    }

    function callModelAndView() {
        return callEncrypted('/crypto/model-and-view?userId=' + encodeURIComponent(userId()));
    }

    async function callPlain() {
        const res = await fetch('/crypto/plain');
        log('평문 응답:\n' + JSON.stringify(await res.json(), null, 2));
    }

    // @Encrypted API 호출 공통 함수: 공개키를 헤더로 보내고 응답을 복호화한다
    async function callEncrypted(url, options = {}) {
        // 1. RSA 공개키 export (SPKI → base64)
        const spki = await crypto.subtle.exportKey('spki', keyPair.publicKey);
        const rsaPublicKey = btoa(String.fromCharCode(...new Uint8Array(spki)));

        // 2. 서버 요청
        const res = await fetch(url, {
            ...options,
            headers: { ...options.headers, 'X-RSA-Public-Key': rsaPublicKey }
        });
        if (!res.ok) {
            log('요청 실패: ' + res.status);
            return;
        }
        const { encData, encryptedAesKey } = await res.json();
        log(url + ' 응답 수신\nencryptedAesKey: ' + encryptedAesKey.substring(0, 40) + '...\nencData: ' + encData.substring(0, 60) + '...');

        // 3. RSA 비밀키로 AES 키 복호화
        const aesKeyBytes = await crypto.subtle.decrypt(
            { name: 'RSA-OAEP' },
            keyPair.privateKey,
            base64ToBytes(encryptedAesKey)
        );

        // 4. JWE(encData) 복호화
        const plaintext = await decryptJwe(encData, aesKeyBytes);
        log('복호화된 응답:\n' + JSON.stringify(JSON.parse(plaintext), null, 2));
    }

    function userId() {
        return document.getElementById('userId').value;
    }

    // JWE compact (dir + A256GCM) 복호화
    // 형식: base64url(header).''(dir이므로 빈값).base64url(iv).base64url(ciphertext).base64url(tag)
    async function decryptJwe(compact, aesKeyBytes) {
        const parts = compact.split('.');
        const iv         = b64urlToBytes(parts[2]);
        const ciphertext = b64urlToBytes(parts[3]);
        const authTag    = b64urlToBytes(parts[4]);
        // AAD = ASCII(base64url(JWE Protected Header)) = parts[0] 그대로
        const aad = new TextEncoder().encode(parts[0]);

        // Web Crypto AES-GCM: ciphertext + authTag 연결
        const combined = new Uint8Array(ciphertext.length + authTag.length);
        combined.set(ciphertext);
        combined.set(authTag, ciphertext.length);

        const aesKey = await crypto.subtle.importKey('raw', aesKeyBytes, 'AES-GCM', false, ['decrypt']);
        const plainBuf = await crypto.subtle.decrypt(
            { name: 'AES-GCM', iv, tagLength: 128, additionalData: aad },
            aesKey,
            combined
        );
        return new TextDecoder().decode(plainBuf);
    }

    function b64urlToBytes(b64url) {
        const b64 = b64url.replace(/-/g, '+').replace(/_/g, '/');
        const bin = atob(b64);
        return new Uint8Array([...bin].map(c => c.charCodeAt(0)));
    }

    function base64ToBytes(b64) {
        const bin = atob(b64);
        return new Uint8Array([...bin].map(c => c.charCodeAt(0)));
    }

    function log(msg) {
        document.getElementById('result').textContent += msg + '\n\n';
    }
</script>
</body>
</html>
