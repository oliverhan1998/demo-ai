package com.sdcp.common.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.base.BasePageQuery;
import com.sdcp.common.result.PageResult;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class PageHelper {
    private PageHelper() {}

    public static <T> Page<T> toPage(BasePageQuery query) {
        return new Page<>(query.getPageNum(), query.getPageSize());
    }

    public static <T> PageResult<T> toPageResult(IPage<T> page) {
        return PageResult.of(
                page.getRecords(),
                page.getTotal(),
                (int) page.getCurrent(),
                (int) page.getSize()
        );
    }

    public static <T, R> PageResult<R> toPageResult(IPage<T> page, Function<T, R> converter) {
        List<R> records = page.getRecords().stream()
                .map(converter)
                .collect(Collectors.toList());
        return PageResult.of(
                records,
                page.getTotal(),
                (int) page.getCurrent(),
                (int) page.getSize()
        );
    }
}
