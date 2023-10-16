package org.jeecg.common.system.vo;

import io.swagger.annotations.ApiModelProperty;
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

    @ApiModelProperty(value = "页标")
    Integer pageNo;

    @ApiModelProperty(value = "页码")
    Integer pageSize;

    public Integer getPageNo() {
        return pageNo==null?1:pageNo;
    }

    public Integer getPageSize() {
        return pageSize==null?10:pageNo;
    }
}
