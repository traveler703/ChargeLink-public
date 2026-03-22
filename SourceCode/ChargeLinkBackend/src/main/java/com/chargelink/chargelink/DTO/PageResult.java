package com.chargelink.chargelink.DTO;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装类
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {
    /**
     * 当前页数据列表
     */
    private List<T> list;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码（从1开始）
     */
    private Integer currentPage;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer totalPages;

    public PageResult(List<T> list, Long total, Integer currentPage, Integer pageSize) {
        this.list = list;
        this.total = total;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        // 计算总页数
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }

    public PageResult() {
    }
}

