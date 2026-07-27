package com.tuan.parking.repository;

import com.tuan.parking.dto.response.TicketSummaryResponse;
import com.tuan.parking.model.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    /**
     * Tìm vé gần nhất của một xe mà chưa có check-out time.
     * Sắp xếp theo checkInTime giảm dần để lấy vé mới nhất.
     */
    @Query("SELECT t FROM ParkingTicket t WHERE t.vehicle.id = :vehicleId AND t.checkOutTime IS NULL ORDER BY t.checkInTime DESC")
    Optional<ParkingTicket> findLatestByVehicleIdAndCheckOutIsNull(@Param("vehicleId") Long vehicleId);

    /**
     * Lấy danh sách vé trong ngày hiện tại.
     * - Sử dụng DTO Projection (SELECT new) để chỉ lấy các trường cần thiết.
     */
    @Query("""
           SELECT new com.tuan.parking.dto.response.TicketSummaryResponse(
               t.id,
               v.licensePlate,
               z.name,
               t.checkInTime,
               t.checkOutTime
           )
           FROM ParkingTicket t
           JOIN t.vehicle v
           JOIN t.zone z
           WHERE DATE(t.checkInTime) = :today
           ORDER BY t.checkInTime DESC
           """)
    List<TicketSummaryResponse> findTodaySummary(LocalDate today);
}