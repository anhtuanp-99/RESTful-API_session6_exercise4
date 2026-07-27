package com.tuan.parking.dto.request;

import com.tuan.parking.model.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleCreateRequest {
    private String licensePlate;
    private String color;
    private VehicleType type;
}