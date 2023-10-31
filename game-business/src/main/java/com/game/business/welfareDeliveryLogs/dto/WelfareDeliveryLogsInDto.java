package com.game.business.welfareDeliveryLogs.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecg.common.system.vo.PageListVo;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareDeliveryLogsInDto extends PageListVo {

    /**
     * 活动类型
     */
    @ApiModelProperty("活动类型 3 投注返奖")
    private Integer welfareType;

    /**
     * 奖励状态 0 未领取 1 已领取 2 已失效
     */
    @ApiModelProperty("奖励状态 0 未领取 1 已领取 2 已失效")
    private Integer status;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    private String startDate;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    private String endDate;

}
