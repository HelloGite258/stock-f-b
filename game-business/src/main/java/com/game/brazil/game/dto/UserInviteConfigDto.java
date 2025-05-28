package com.game.brazil.game.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class UserInviteConfigDto {

    @ApiModelProperty("被邀请人-需要充值金额")
    private BigDecimal depositSum;

    @ApiModelProperty("总奖励")
    private BigDecimal totalSum;
    //活动id
    private Long id;

    @ApiModelProperty("奖励列表")
    List<UserInviteParamConfigDto> data = new ArrayList<>();
}
