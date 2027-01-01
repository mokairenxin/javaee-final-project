package cn.campus.kit.common;

import java.util.Arrays;

/** 与 HTTP 状态保持一致，便于前端统一处理。 */
public enum ErrorCode {
    INVALID(400), LOGIN_REQUIRED(401), DENIED(403), NOT_FOUND(404), METHOD(405),
    CONFLICT(409), TOO_LARGE(413), UNSUPPORTED(415), INTERNAL(500);

    private final int code;
    ErrorCode(int code) { this.code = code; }
    public int code() { return code; }

    public static ErrorCode of(int code) {
        return Arrays.stream(values()).filter(e -> e.code == code).findFirst().orElse(INTERNAL);
    }
}
