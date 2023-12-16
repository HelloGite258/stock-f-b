package com.game.business.referral.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/16
 */
@Data
public class BettingStatisticsDetailsSummaryOutDto {
    @ApiModelProperty(value = "投注金额")
    private BigDecimal bettingAmount;

    @ApiModelProperty(value = "投注数量")
    private Integer betsNumber;

    @ApiModelProperty(value = "输赢")
    private BigDecimal winLose;

    @ApiModelProperty(value = "数据集合")
    IPage<BettingStatisticsDetailsOutDto> bettingStatisticsDetailsOutDtoIPage;

}
