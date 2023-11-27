package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
public class MyInvitationDataOutDto {

    @ApiModelProperty(value = "佣金数据")
    private InvitationCommissionOutDto invitationCommissionOutDto = new InvitationCommissionOutDto();

    @ApiModelProperty(value = "下级总数据")
    private LowerLevelTotalDataOutDto lowerLevelTotalDataOutDto = new LowerLevelTotalDataOutDto();

    @ApiModelProperty(value = "下级总投注数据")
    private LowerLevelTotalBettingDataOutDto lowerLevelTotalBettingDataOutDto = new LowerLevelTotalBettingDataOutDto();
}
