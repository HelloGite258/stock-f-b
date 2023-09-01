package com.hash.modules.dto.in;

import lombok.Data;

/**
 * @author Yu
 * date 2023-05-24 13:53
 * Version 1.0
 * @ClassName BasePageInDto
 * @Description TODO
 */
@Data
public class BasePageInDto {

    Integer pageIdx;
    Integer pageSize;

    public Integer getPageIdx() {
        return pageIdx==null?1:pageIdx;
    }

    public Integer getPageSize() {
        return pageSize==null?10:pageSize;
    }
}
