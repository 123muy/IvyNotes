package org.example.ivynotes.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> {
    private long total;
    private long page;
    private long size;
    private List<T> list;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.total = page.getTotal();
        result.page = page.getCurrent();
        result.size = page.getSize();
        result.list = page.getRecords();
        return result;
    }
}

