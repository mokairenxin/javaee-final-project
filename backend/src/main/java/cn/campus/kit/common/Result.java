package cn.campus.kit.common;

/** 业务数据与错误均使用同一结构，文件接口成功时直接返回文件流。 */
public record Result<T>(int code, String message, T data) {
    public static <T> Result<T> ok(T value) {
        return new Result<>(200, "操作成功", value);
    }

    public static Result<Void> ok() {
        return ok(null);
    }

    public static Result<Void> fail(ErrorCode error, String message) {
        return new Result<>(error.code(), message, null);
    }
}
