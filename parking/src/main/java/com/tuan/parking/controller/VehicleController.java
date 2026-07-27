package com.tuan.parking.controller;

import com.tuan.parking.common.ApiResponse;
import com.tuan.parking.common.PageResponse;
import com.tuan.parking.dto.request.VehicleCreateRequest;
import com.tuan.parking.dto.response.VehicleResponse;
import com.tuan.parking.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<VehicleResponse>>> getVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String keyword
    ) {
        PageResponse<VehicleResponse> vehiclePage = vehicleService.getPagedVehicles(
                page, size, sortBy, direction, keyword
        );

        return ResponseEntity.ok(
                ApiResponse.success(vehiclePage, "Lấy danh sách xe thành công")
        );
    }

    /**
     * Tạo mới một xe.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<VehicleResponse>> createVehicle(
            @RequestBody VehicleCreateRequest request
    ) {
        VehicleResponse created = vehicleService.createVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Tạo xe thành công"));
    }
}