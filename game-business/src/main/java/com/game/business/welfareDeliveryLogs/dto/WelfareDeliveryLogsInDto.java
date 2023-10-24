package com.game.business.welfareDeliveryLogs.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.system.vo.PageListVo;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareDeliveryLogsInDto extends PageListVo {

    /**
     * 奖励状态 0 未领取 1 已领取 2 已失效
     */
    @ApiModelProperty("奖励状态 0 未领取 1 已领取 2 已失效")
    private Integer status;

}
