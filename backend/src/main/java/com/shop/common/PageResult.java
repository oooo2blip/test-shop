package com.shop.common;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    
    private List<T> list;
    private long total;
    private int page;
    private int size;
    private int totalPages;
    
    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(
            page.getContent(),
            page.getTotalElements(),
            page.getNumber(),
            page.getSize(),
            page.getTotalPages()
        );
    }
    
    public static <T> PageResult<T> of(List<T> list, long total, int page, int size, int totalPages) {
        return new PageResult<>(list, total, page, size, totalPages);
    }
}
