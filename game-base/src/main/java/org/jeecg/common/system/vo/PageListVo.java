package org.jeecg.common.system.vo;

import lombok.Data;

/**
 * @author Yu
 * date 2023-10-16 11:12
 * Version 1.0
 * @ClassName PageListVo
 * @Description TODO
 */
@Data
public class PageListVo {
    Integer pageNo;
    Integer pageSize;

    public Integer getPageNo() {
        return pageNo==null?1:pageNo;
    }

    public Integer getPageSize() {
        return pageSize==null?10:pageNo;
    }
}
