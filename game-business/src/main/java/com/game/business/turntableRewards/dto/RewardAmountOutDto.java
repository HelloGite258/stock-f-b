package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Data
public class RewardAmountOutDto {

    @ApiModelProperty(value = "说明-html文本")
    private String description;

    @ApiModelProperty(value = "玩家摇奖信息")
    private TurntableRewardsOutDto turntableRewardsOutDto;

    private List<RewardAmountListOutDto> rewardAmountListOutDto = new ArrayList<>();

}
