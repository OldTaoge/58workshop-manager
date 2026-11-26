package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes = AccessControlController.class)
public class AccessControlValidationAdvice {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalidOperation(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(ApiResponse.error(error.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> invalidFields(MethodArgumentNotValidException error) {
        String message = error.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getDefaultMessage()).distinct()
                .collect(java.util.stream.Collectors.joining("；"));
        return ResponseEntity.badRequest().body(ApiResponse.error(message));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> changedData() {
        return ResponseEntity.badRequest().body(ApiResponse.error("管理编号已被使用或关联对象已变化，请核对后重试"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> invalidBody() {
        return ResponseEntity.badRequest().body(ApiResponse.error("设备信息或通行规则格式错误，请核对后重试"));
    }
}
