package com.example.box.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

/**
 * Custom exception representing HTTP logical errors.
 * Ngoại lệ tùy chỉnh đại diện cho các lỗi logic HTTP.
 *
 * @author NatswarChuan
 */
@Getter
public class HttpException extends RuntimeException {

    /**
     * The HTTP status code associated with this exception.
     * Mã trạng thái HTTP liên kết với ngoại lệ này.
     */
    private final HttpStatus status;

    /**
     * Constructs a new HttpException with the specified HTTP status and detail message.
     * Khởi tạo một HttpException mới với trạng thái HTTP và thông điệp chi tiết được chỉ định.
     *
     * @param status  The HTTP status / Trạng thái HTTP
     * @param message The detail message / Thông điệp chi tiết
     */
    public HttpException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    /**
     * Constructs a new HttpException with the specified HTTP status, detail message, and cause.
     * Khởi tạo một HttpException mới với trạng thái HTTP, thông điệp chi tiết và nguyên nhân được chỉ định.
     *
     * @param status  The HTTP status / Trạng thái HTTP
     * @param message The detail message / Thông điệp chi tiết
     * @param cause   The cause of the exception / Nguyên nhân của ngoại lệ
     */
    public HttpException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
