package com.legal.analysis.exception;

import com.legal.analysis.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<R<Object>> handleBusinessException(BusinessException e, HttpServletRequest request) {
        logger.error("业务异常: {}", e.getMessage());
        return ResponseEntity.ok(R.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<R<Object>> handleAuthenticationException(AuthenticationException e, HttpServletRequest request) {
        logger.error("认证异常: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(R.error(401, "认证失败：" + e.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<R<Object>> handleBadCredentialsException(BadCredentialsException e, HttpServletRequest request) {
        logger.error("凭证异常: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(R.error(401, "用户名或密码错误"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<R<Object>> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        logger.error("权限异常: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(R.error(403, "权限不足"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Object>> handleValidationException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
        logger.error("参数验证异常: {}", message);
        return ResponseEntity.badRequest().body(R.error(400, "参数验证失败：" + message));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<R<Object>> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
        logger.error("参数绑定异常: {}", message);
        return ResponseEntity.badRequest().body(R.error(400, "参数绑定失败：" + message));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<R<Object>> handleMaxUploadSizeException(MaxUploadSizeExceededException e, HttpServletRequest request) {
        logger.error("文件上传大小超限: {}", e.getMessage());
        return ResponseEntity.badRequest().body(R.error(400, "上传文件大小超过限制"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<Object>> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        logger.error("参数异常: {}", e.getMessage());
        return ResponseEntity.badRequest().body(R.error(400, "参数错误：" + e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Object>> handleGenericException(Exception e, HttpServletRequest request) {
        logger.error("系统异常: ", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(R.error(500, "系统内部错误"));
    }
}