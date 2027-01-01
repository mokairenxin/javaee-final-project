package cn.campus.kit.common;

public class BizException extends RuntimeException {
    private final ErrorCode error;

    public BizException(int code, String message) {
        super(message);
        this.error = ErrorCode.of(code);
    }

    public ErrorCode error() { return error; }
}
