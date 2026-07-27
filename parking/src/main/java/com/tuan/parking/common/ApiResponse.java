package com.tuan.parking.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * Trạng thái thành công hay thất bại của request.
     */
    private boolean success;

    /**
     * Thông báo chi tiết (dành cho client hiển thị).
     */
    private String message;

    /**
     * Dữ liệu trả về (có thể là một đối tượng, danh sách, hoặc null nếu không có dữ liệu).
     */
    private T data;

    // ==================== Factory Methods ====================

    /**
     * Tạo response thành công với dữ liệu và message tùy chỉnh.
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Tạo response thành công với dữ liệu và message mặc định "Thành công".
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Thành công");
    }

    /**
     * Tạo response thành công không có dữ liệu (ví dụ: xóa thành công).
     */
    public static <T> ApiResponse<T> success(String message) {
        return success(null, message);
    }

    /**
     * Tạo response thất bại với message lỗi.
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}