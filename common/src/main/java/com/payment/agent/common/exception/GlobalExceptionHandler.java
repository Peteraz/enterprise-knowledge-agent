package com.payment.agent.common.exception;

import com.payment.agent.common.api.ApiResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 统一将异常映射为稳定的 HTTP 状态和业务错误码，避免向客户端泄露内部异常细节。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResult<Void>> handleBusinessException(BusinessException exception,
                                                                    HttpServletRequest request) {
        HttpStatus status = statusOf(exception.getCode());
        if (status.is5xxServerError() && exception.getCause() != null) {
            log.error("api_request_failed code={} status={} method={} path={}", exception.getCode(),
                    status.value(), request.getMethod(), request.getRequestURI(), exception);
        } else {
            log.warn("api_request_rejected code={} status={} method={} path={}", exception.getCode(),
                    status.value(), request.getMethod(), request.getRequestURI());
        }
        return ResponseEntity.status(status).body(ApiResult.failure(exception.getCode(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResult<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("请求参数不合法");
        return badRequest(request, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResult<Void>> handleConstraintViolationException(ConstraintViolationException exception,
                                                                                HttpServletRequest request) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                .orElse("请求参数不合法");
        return badRequest(request, message);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiResult<Void>> handleRequestFormatException(Exception exception, HttpServletRequest request) {
        return badRequest(request, "请求格式或参数类型不合法");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResult<Void>> handleAccessDeniedException(AccessDeniedException exception,
                                                                         HttpServletRequest request) {
        log.warn("api_request_forbidden method={} path={}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResult.failure(ErrorCode.FORBIDDEN, "无权访问该资源"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> handleUnexpectedException(Exception exception, HttpServletRequest request) {
        log.error("api_request_failed code={} method={} path={}", ErrorCode.INTERNAL_ERROR,
                request.getMethod(), request.getRequestURI(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResult.failure(ErrorCode.INTERNAL_ERROR, "系统繁忙，请稍后重试"));
    }

    private ResponseEntity<ApiResult<Void>> badRequest(HttpServletRequest request, String message) {
        log.warn("api_request_invalid method={} path={}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.badRequest().body(ApiResult.failure(ErrorCode.BAD_REQUEST, message));
    }

    private HttpStatus statusOf(Integer code) {
        if (Integer.valueOf(ErrorCode.UNAUTHORIZED).equals(code)) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (Integer.valueOf(ErrorCode.FORBIDDEN).equals(code)) {
            return HttpStatus.FORBIDDEN;
        }
        if (Integer.valueOf(ErrorCode.NOT_FOUND).equals(code)) {
            return HttpStatus.NOT_FOUND;
        }
        if (Integer.valueOf(ErrorCode.CONFLICT).equals(code)) {
            return HttpStatus.CONFLICT;
        }
        if (Integer.valueOf(ErrorCode.INTERNAL_ERROR).equals(code)) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return HttpStatus.BAD_REQUEST;
    }
}