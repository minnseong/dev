package minnseong.crypto;

public record ApiResponseVO(String code, String message, Object data) {

    public static ApiResponseVO success(Object data) {
        return new ApiResponseVO("0000", "성공", data);
    }
}
