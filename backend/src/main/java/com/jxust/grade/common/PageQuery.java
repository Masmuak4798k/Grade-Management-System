package com.jxust.grade.common;

import lombok.Data;

/**
 * 通用分页查询参数
 */
@Data
public class PageQuery {

    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;

    public int getOffset() {
        int num = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        return (num - 1) * size;
    }

    public int getSize() {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    public String getKw() {
        return keyword == null || keyword.isBlank() ? null : keyword.trim();
    }
}
