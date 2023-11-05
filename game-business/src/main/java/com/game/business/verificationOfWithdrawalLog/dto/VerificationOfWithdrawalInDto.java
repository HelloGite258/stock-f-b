package com.game.business.verificationOfWithdrawalLog.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class VerificationOfWithdrawalInDto {

    @ApiModelProperty(value = "打码单id")
    private Long id;

    @ApiModelProperty(value = "打码单设置差额")
    private BigDecimal value;

}
