package com.tuan.parking.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> item;
    private int page;
    private int size;
    private int totalItem;
    private int totalPage;
    private boolean isLast;

    public static <T> PageResponse<T> fromPage(Page<T> page) {
        return new PageResponse<>(
                page.getContent(), // Danh sách items
                page.getNumber(),  // Số trang hiện tại
                page.getSize(),    // Kích thước số trang
                (int) page.getTotalElements(), // Tổng số bản ghi
                page.getTotalPages(), // Tổng số trang
                page.isLast()      // Có phải trang cuối không
        );
    }
}
