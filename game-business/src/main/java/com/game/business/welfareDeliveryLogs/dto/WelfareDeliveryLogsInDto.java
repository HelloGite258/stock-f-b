package com.game.business.welfareDeliveryLogs.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NonNull;
import org.jeecg.common.system.vo.PageListVo;

@EqualsAndHashCode(callSuper = true)
@Data
public class WelfareDeliveryLogsInDto extends PageListVo {

    /**
     * 活动类型
     */
    @ApiModelProperty("活动类型 1 邀请奖励 2 充值返佣 3 投注返奖 4 新人奖励 5 签到奖励 6 VIP升级奖励 7 转介奖励")
    private Integer welfareType;

    /**
     * 奖励状态 0 未领取 1 已领取 2 已失效
     */
    @ApiModelProperty("奖励状态 0 未领取 1 已领取 2 已失效")
    private Integer status;

    /**
     * 搜索时间类型 1 当天 2 昨天 3 近七天 4 近三十天
     */
    @ApiModelProperty(value = "查询类型 1.当天 2.昨天 3.近7天 4.近30天")
    private Integer searchDay;

}
