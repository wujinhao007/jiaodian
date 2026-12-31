package com.jiaodian.jiaodian.vo;

import java.util.List;

import lombok.Data;

/**
 * 通用分页结果，供统计与台账列表接口返回。
 *
 * @param <T> 列表元素类型
 */
@Data
public class PageResultVO<T> {
    /** 满足条件的记录总数。 */
    private long total;
    /** 当前页记录。 */
    private List<T> list;

    public PageResultVO(long total, List<T> list) {
        this.total = total;
        this.list = list;
    }
}
