package com.tuan.parking.service;

import com.tuan.parking.common.PageResponse;
import com.tuan.parking.dto.request.VehicleCreateRequest;
import com.tuan.parking.dto.response.VehicleResponse;
import com.tuan.parking.model.Vehicle;
import com.tuan.parking.model.enums.VehicleType;
import com.tuan.parking.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    /**
     * Lấy danh sách xe có phân trang, sắp xếp và tìm kiếm theo biển số.
     * @return PageResponse<VehicleResponse>
     */
    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> getPagedVehicles(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword
    ) {
        // 1. Safety check page
        if (page < 0) page = 0;

        // 2. Xác định Sort
        Sort sort;
        if (direction == null || sortBy == null || sortBy.trim().isEmpty()) {
            sort = Sort.unsorted();
        } else {
            Sort.Direction dir = direction.equalsIgnoreCase("ASC")
                    ? Sort.Direction.ASC
                    : Sort.Direction.DESC;
            sort = Sort.by(dir, sortBy);
        }

        // 3. Tạo Pageable
        Pageable pageable = PageRequest.of(page, size, sort);

        // 4. Gọi repository
        Page<VehicleResponse> vehiclePage = vehicleRepository.findAllByKeyword(keyword, pageable);

        // 5. Chuyển sang PageResponse
        return PageResponse.fromPage(vehiclePage);
    }

    /**
     * Tạo mới một xe.
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleCreateRequest request) {
        // Kiểm tra trùng biển số (nếu cần)

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setColor(request.getColor());
        vehicle.setType(request.getType());

        Vehicle saved = vehicleRepository.save(vehicle);
        return new VehicleResponse(
                saved.getId(),
                saved.getLicensePlate(),
                saved.getColor(),
                saved.getType()
        );
    }
}