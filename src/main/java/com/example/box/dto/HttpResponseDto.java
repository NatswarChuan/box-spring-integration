package com.example.box.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.example.box.constant.BoxConstants.MSG_SUCCESS_DEFAULT;

/**
 * Standard HTTP Response Data Transfer Object.
 * Đối tượng truyền dữ liệu phản hồi HTTP chuẩn.
 *
 * @author NatswarChuan
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HttpResponseDto<T> {

    /**
     * Indicates if the request was successful.
     * Cho biết yêu cầu có thành công hay không.
     */
    private boolean success;

    /**
     * The response message.
     * Thông điệp phản hồi.
     */
    private String message;

    /**
     * The payload data.
     * Dữ liệu tải trọng.
     */
    private T data;

    /**
     * Creates a success response with a default message.
     * Tạo một phản hồi thành công với thông điệp mặc định.
     *
     * @param data The response data / Dữ liệu phản hồi
     * @param <T>  The type of the data / Kiểu của dữ liệu
     * @return HttpResponseDto<T>
     */
    public static <T> HttpResponseDto<T> success(T data) {
        return new HttpResponseDto<>(true, MSG_SUCCESS_DEFAULT, data);
    }

    /**
     * Creates a success response with a custom message.
     * Tạo một phản hồi thành công với thông điệp tùy chỉnh.
     *
     * @param message The custom success message / Thông điệp thành công tùy chỉnh
     * @param data    The response data / Dữ liệu phản hồi
     * @param <T>     The type of the data / Kiểu của dữ liệu
     * @return HttpResponseDto<T>
     */
    public static <T> HttpResponseDto<T> success(String message, T data) {
        return new HttpResponseDto<>(true, message, data);
    }

    /**
     * Creates an error response.
     * Tạo một phản hồi lỗi.
     *
     * @param message The error message / Thông điệp lỗi
     * @param <T>     The type of the data / Kiểu của dữ liệu
     * @return HttpResponseDto<T>
     */
    public static <T> HttpResponseDto<T> error(String message) {
        return new HttpResponseDto<>(false, message, null);
    }
}
