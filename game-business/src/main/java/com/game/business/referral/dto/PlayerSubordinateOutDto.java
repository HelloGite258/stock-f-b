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
public class PlayerSubordinateOutDto {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "注册时间")
    private Date registrationTime;

    @ApiModelProperty(value = "玩家总充值")
    private BigDecimal totalRecharge;

    @ApiModelProperty(value = "玩家总投注")
    private BigDecimal playerTotalBet;

    @ApiModelProperty(value = "玩家输赢")
    private BigDecimal playerWinOrLose;

}
