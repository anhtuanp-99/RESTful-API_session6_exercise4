package com.tuan.parking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO tóm tắt thông tin vé xe.
 * Chỉ chứa các trường cần thiết để hiển thị lên bảng điều khiển.
 * Dùng cho DTO Projection trong JPQL.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketSummaryResponse {
    private Long id;
    private String licensePlate;      // biển số xe (từ Vehicle)
    private String zoneName;          // tên khu vực (từ Zone)
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
}