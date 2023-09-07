package com.game.business.dto.in;

import lombok.Data;

@Data
public class BasePageInDto {

    Integer pageIdx;

    Integer pageSize;

    public Integer getPageIdx() {
        return pageIdx == null ? 1 : pageIdx;
    }

    public Integer getPageSize() {
        return pageSize == null ? 10 : pageSize;
    }
}
