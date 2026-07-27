package com.tuan.parking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "zones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "occupied_spots", nullable = false)
    private Integer occupiedSpots = 0;   // Số chỗ đã dùng, mặc định 0

    // Quan hệ 1-N với ParkingTicket
    // mappedBy = "zone" -> field zone trong ParkingTicket
    @OneToMany(mappedBy = "zone", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ParkingTicket> parkingTickets = new ArrayList<>();

    // Helper methods để quản lý số chỗ trống
    public void incrementOccupied() {
        this.occupiedSpots++;
    }

    public void decrementOccupied() {
        if (this.occupiedSpots > 0) {
            this.occupiedSpots--;
        }
    }

    public boolean hasAvailableSpots() {
        return this.occupiedSpots < this.capacity;
    }
}