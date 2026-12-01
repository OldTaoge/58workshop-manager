package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes = {UserController.class, DepartmentController.class})
public class DirectoryValidationAdvice {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalidOperation(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(ApiResponse.error(exception.getMessage()));
    }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<?> changedDependencies() {
        return ResponseEntity.badRequest().body(ApiResponse.error("关联关系已变化，无法完成操作，请刷新并查看删除前检查"));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> invalidFields(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + "：" + error.getDefaultMessage()).distinct()
                .collect(java.util.stream.Collectors.joining("；"));
        return ResponseEntity.badRequest().body(ApiResponse.error(message));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> invalidBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.badRequest().body(ApiResponse.error("请求字段不完整或格式错误，请刷新页面后重试；部门上级必须明确选择或留空"));
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<?> uploadTooLarge(org.springframework.web.multipart.MaxUploadSizeExceededException exception) {
        return ResponseEntity.badRequest().body(ApiResponse.error("上传文件大小超出限制（单文件上限 50MB，整批上限 100MB）"));
    }
}
