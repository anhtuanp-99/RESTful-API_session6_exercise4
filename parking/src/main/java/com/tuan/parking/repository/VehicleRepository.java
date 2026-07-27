package com.tuan.parking.repository;

import com.tuan.parking.dto.response.VehicleResponse;
import com.tuan.parking.model.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    /**
     * DTO Projection với JPQL
     * - Nếu keyword null hoặc rỗng → không lọc theo biển số.
     * - Tìm kiếm gần đúng theo biển số, không phân biệt hoa thường.
     */
    @Query("""
           SELECT new com.tuan.parking.dto.response.VehicleResponse(
               v.id,
               v.licensePlate,
               v.color,
               v.type
           )
           FROM Vehicle v
           WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(v.licensePlate) LIKE LOWER(CONCAT('%', :keyword, '%')))
           """)
    Page<VehicleResponse> findAllByKeyword(
            @Param("keyword") String keyword,
            Pageable pageable
    );
}