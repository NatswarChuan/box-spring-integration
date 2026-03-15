package com.example.box.exception;

import com.example.box.dto.HttpResponseDto;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * Global application exception handler to translate exceptions to standard HTTP
 * responses.
 * Trình xử lý ngoại lệ toàn cục của ứng dụng để chuyển dịch ngoại lệ thành các
 * phản hồi HTTP chuẩn.
 *
 * @author NatswarChuan
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles custom HttpException and translates it to an appropriate HTTP response.
     * Xử lý ngoại lệ HttpException tùy chỉnh và chuyển dịch nó thành phản hồi HTTP phù hợp.
     *
     * @param e The custom HTTP exception / Ngoại lệ HTTP tùy chỉnh
     * @return ResponseEntity containing the error details / ResponseEntity chứa thông tin chi tiết về lỗi
     */
    @ExceptionHandler(HttpException.class)
    public ResponseEntity<HttpResponseDto<Void>> handleHttpException(HttpException e) {
        log.error("HttpException: {}", e.getMessage(), e);
        return ResponseEntity
                .status(Objects.requireNonNull(e.getStatus()))
                .body(HttpResponseDto.error(e.getMessage()));
    }

    /**
     * Handles all other unhandled exceptions and translates them to a 500 Internal Server Error response.
     * Xử lý tất cả các ngoại lệ chưa được xử lý khác và chuyển dịch chúng thành phản hồi Lỗi Máy Chủ Nội Bộ 500.
     *
     * @param e The unhandled exception / Ngoại lệ chưa được xử lý
     * @return ResponseEntity containing the error details / ResponseEntity chứa thông tin chi tiết về lỗi
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<HttpResponseDto<Void>> handleException(Exception e) {
        log.error("Unhandled Exception: {}", e.getMessage(), e);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(HttpResponseDto.error(e.getMessage()));
    }
}
