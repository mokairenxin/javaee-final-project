package cn.campus.kit.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.*;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** 将参数和业务错误翻译为可展示的信息，不向客户端暴露数据库或磁盘细节。 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<Result<Void>> fail(ErrorCode code, String message) {
        return ResponseEntity.status(code.code()).body(Result.fail(code, message));
    }

    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<Void>> business(BizException e) {
        return fail(e.error(), e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> validation(BindException e) {
        var field = e.getBindingResult().getFieldError();
        return fail(ErrorCode.INVALID, field == null ? "请检查表单" : field.getDefaultMessage());
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class,
        HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
        ServletRequestBindingException.class})
    public ResponseEntity<Result<Void>> malformed(Exception e) {
        return fail(ErrorCode.INVALID, "请求参数缺失或格式不正确");
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Result<Void>> upload(MultipartException e) {
        return fail(ErrorCode.TOO_LARGE, "请检查上传格式和文件大小，单个文件最多 5 MB");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> duplicate(DuplicateKeyException e) {
        return fail(ErrorCode.CONFLICT, "用户名、分类名称或器材编号已存在");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result<Void>> referenced(DataIntegrityViolationException e) {
        return fail(ErrorCode.CONFLICT, "数据存在关联或已变更，请检查后重试");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Result<Void>> notFound() {
        return fail(ErrorCode.NOT_FOUND, "资源不存在");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> method() {
        return fail(ErrorCode.METHOD, "请求方式不支持");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Result<Void>> media() {
        return fail(ErrorCode.UNSUPPORTED, "内容类型不支持");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> unexpected(Exception e) {
        log.error("服务处理失败", e);
        return fail(ErrorCode.INTERNAL, "服务暂时不可用，请稍后重试");
    }
}
