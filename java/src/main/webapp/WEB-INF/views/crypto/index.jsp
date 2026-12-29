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
<button onclick="run()">요청</button>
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

    async function run() {
        // 1. RSA 공개키 export (SPKI → base64)
        const spki = await crypto.subtle.exportKey('spki', keyPair.publicKey);
        const rsaPublicKey = btoa(String.fromCharCode(...new Uint8Array(spki)));

        // 2. 서버 요청
        const res = await fetch('/crypto/process', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ rsaPublicKey, userId: document.getElementById('userId').value })
        });
        const { encData, encryptedAesKey } = await res.json();
        log('서버 응답 수신\nencryptedAesKey: ' + encryptedAesKey.substring(0, 40) + '...\nencData: ' + encData.substring(0, 60) + '...');

        // 3. RSA 비밀키로 AES 키 복호화
        const aesKeyBytes = await crypto.subtle.decrypt(
            { name: 'RSA-OAEP' },
            keyPair.privateKey,
            base64ToBytes(encryptedAesKey)
        );
        log('AES 키 복호화 완료 (' + aesKeyBytes.byteLength * 8 + 'bit)');

        // 4. JWE(encData) 복호화
        const plaintext = await decryptJwe(encData, aesKeyBytes);
        log('복호화된 개인정보:\n' + JSON.stringify(JSON.parse(plaintext), null, 2));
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
