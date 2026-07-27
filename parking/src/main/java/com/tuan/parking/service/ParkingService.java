package com.tuan.parking.service;

import com.tuan.parking.dto.request.TicketRequest;
import com.tuan.parking.dto.response.TicketResponse;
import com.tuan.parking.dto.response.TicketSummaryResponse;
import com.tuan.parking.model.ParkingTicket;
import com.tuan.parking.model.Vehicle;
import com.tuan.parking.model.Zone;
import com.tuan.parking.repository.ParkingTicketRepository;
import com.tuan.parking.repository.VehicleRepository;
import com.tuan.parking.repository.ZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParkingService {

    private final ParkingTicketRepository ticketRepository;
    private final VehicleRepository vehicleRepository;
    private final ZoneRepository zoneRepository;

    /**
     * Xe vào bãi (Check-in).
     */
    @Transactional
    public TicketResponse checkIn(TicketRequest request) {
        // 1. Tìm Vehicle, nếu không có thì ném exception
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy xe với id: " + request.getVehicleId()));

        // 2. Tìm Zone, nếu không có thì ném exception
        Zone zone = zoneRepository.findById(request.getZoneId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khu vực với id: " + request.getZoneId()));

        // 3. Kiểm tra còn chỗ trống không
        if (!zone.hasAvailableSpots()) {
            throw new IllegalStateException("Khu vực " + zone.getName() + " đã đầy!");
        }

        // 4. Kiểm tra xe đã có vé đang hoạt động chưa (chưa checkout)
        boolean hasActiveTicket = ticketRepository.findLatestByVehicleIdAndCheckOutIsNull(vehicle.getId()).isPresent();
        if (hasActiveTicket) {
            throw new IllegalStateException("Xe " + vehicle.getLicensePlate() + " đã có vé đang hoạt động!");
        }

        // 5. Tạo vé mới
        ParkingTicket ticket = new ParkingTicket();
        ticket.setVehicle(vehicle);
        ticket.setZone(zone);
        ticket.setCheckInTime(LocalDateTime.now());
        // checkOutTime vẫn null

        // 6. Cập nhật số chỗ đã dùng của Zone
        zone.incrementOccupied();   // tăng occupiedSpots lên 1
        zoneRepository.save(zone);  // cập nhật zone

        // 7. Lưu vé
        ParkingTicket savedTicket = ticketRepository.save(ticket);

        // 8. Trả về DTO
        return new TicketResponse(
                savedTicket.getId(),
                vehicle.getLicensePlate(),
                zone.getName(),
                savedTicket.getCheckInTime(),
                savedTicket.getCheckOutTime()   // null
        );
    }

    /**
     * Xe ra bãi (Check-out).
     * @param vehicleId id của xe
     * @return TicketResponse (đã có checkOutTime)
     */
    @Transactional
    public TicketResponse checkOut(Long vehicleId) {
        // 1. Tìm Vehicle, nếu không có thì ném exception
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy xe với id: " + vehicleId));

        // 2. Tìm vé đang hoạt động (chưa checkout)
        ParkingTicket ticket = ticketRepository.findLatestByVehicleIdAndCheckOutIsNull(vehicle.getId())
                .orElseThrow(() -> new IllegalStateException("Xe " + vehicle.getLicensePlate() + " không có vé đang hoạt động!"));

        // 3. Cập nhật checkOutTime
        ticket.setCheckOutTime(LocalDateTime.now());
        ticketRepository.save(ticket);

        // 4. Cập nhật số chỗ đã dùng của Zone (giảm đi 1)
        Zone zone = ticket.getZone();
        zone.decrementOccupied();
        zoneRepository.save(zone);

        // 5. Trả về DTO
        return new TicketResponse(
                ticket.getId(),
                vehicle.getLicensePlate(),
                zone.getName(),
                ticket.getCheckInTime(),
                ticket.getCheckOutTime()
        );
    }

    /**
     * Lấy danh sách vé trong ngày hiện tại.
     * Sử dụng DTO Projection để tối ưu hiệu năng.
     * @return List<TicketSummaryResponse>
     */
    @Transactional(readOnly = true)
    public List<TicketSummaryResponse> getTodaySummary() {
        LocalDate today = LocalDate.now();
        return ticketRepository.findTodaySummary(today);
    }
}