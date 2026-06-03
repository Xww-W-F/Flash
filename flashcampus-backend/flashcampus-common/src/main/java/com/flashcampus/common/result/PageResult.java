package com.flashcampus.common.result;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 分页结果
 */
@Data
public class PageResult<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** 总记录数 */
    private long total;
    
    /** 当前页数据 */
    private List<T> records;
    
    /** 当前页码 */
    private long page;
    
    /** 每页大小 */
    private long size;
    
    /** 总页数 */
    private long pages;

    public PageResult() {}

    public PageResult(long total, List<T> records, long page, long size) {
        this.total = total;
        this.records = records;
        this.page = page;
        this.size = size;
        this.pages = (total + size - 1) / size;
    }

    /**
     * 创建分页结果
     */
    public static <T> PageResult<T> of(long total, List<T> records, long page, long size) {
        return new PageResult<>(total, records, page, size);
    }
}
