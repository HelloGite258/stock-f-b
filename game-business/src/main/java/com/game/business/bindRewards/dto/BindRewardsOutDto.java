package com.game.business.bindRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 绑定奖励返回实体类
 * @author lw
 */
@Data
public class BindRewardsOutDto {

    @ApiModelProperty(value = "说明-html文本")
    private String description;


    @ApiModelProperty(value = "活动详细参数列表")
    List<BindReward> bindRewards = new ArrayList<>();

    @Data
   public static class BindReward{
       @ApiModelProperty(value = "活动类型 1.手机 2.邮箱 3.Telegram 4.银行卡")
       private String activityType;

       @ApiModelProperty(value = "奖励金额")
       private BigDecimal rewardAmount;

       @ApiModelProperty(value = "绑定状态")
       private Boolean bindingStatus = false;

       @ApiModelProperty(value = "领取状态")
       private Boolean claimStatus = false;
   }
}
