package minnseong.crypto;

public class EncryptionContext {

    private static final ThreadLocal<String> RSA_PUBLIC_KEY = new ThreadLocal<>();

    public static void set(String rsaPublicKey) {
        RSA_PUBLIC_KEY.set(rsaPublicKey);
    }

    public static String get() {
        return RSA_PUBLIC_KEY.get();
    }

    public static void clear() {
        RSA_PUBLIC_KEY.remove();
    }
}
