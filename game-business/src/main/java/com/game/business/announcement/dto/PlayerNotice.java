package com.game.business.announcement.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 */
@Data
public class PlayerNotice {
    private String id;
    @ApiModelProperty("通告类型 1:通知公告2:系统消息3:普通邮件4:奖励邮件")
    private String esCategory;
    @ApiModelProperty("发送时间")
    private String esSendTime;
    @ApiModelProperty("消息标题")
    private String esTitle;
    @ApiModelProperty("消息内容")
    private String esContent;
    @ApiModelProperty("0 未读 1 已读")
    private Integer readFlag;
    @ApiModelProperty("0 未领取 1 已领取")
    private Integer claimStatus;
    @ApiModelProperty("奖励金额")
    private BigDecimal rewardBonus;
}
