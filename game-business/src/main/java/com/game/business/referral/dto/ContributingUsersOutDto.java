package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class ContributingUsersOutDto {

    @ApiModelProperty(value = "注册时间")
    private Date registrationTime;

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "下级玩家")
    private Integer playerAccount;

    @ApiModelProperty(value = "玩家总下注")
    private BigDecimal playerTotalBet;

    @ApiModelProperty(value = "玩家提供收益")
    private BigDecimal playerIncome;
}
