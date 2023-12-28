package com.game.business.turntableRewards.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Data
public class RewardAmountOutDto {

    @ApiModelProperty(value = "活动配置信息")
    private String rewardHtml;

    private List<RewardAmountListOutDto> rewardAmountListOutDto;

}
