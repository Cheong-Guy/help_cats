package com.catcare.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public static <T> PageResponse<T> fromIPage(IPage<T> pageData) {
        return new PageResponse<>(
            pageData.getRecords(),
            (int) (pageData.getCurrent() - 1),
            (int) pageData.getSize(),
            pageData.getTotal(),
            (int) pageData.getPages()
        );
    }

    public static <T, R> PageResponse<R> fromIPage(IPage<T> pageData, Function<T, R> mapper) {
        return new PageResponse<>(
            pageData.getRecords().stream().map(mapper).collect(Collectors.toList()),
            (int) (pageData.getCurrent() - 1),
            (int) pageData.getSize(),
            pageData.getTotal(),
            (int) pageData.getPages()
        );
    }
}
