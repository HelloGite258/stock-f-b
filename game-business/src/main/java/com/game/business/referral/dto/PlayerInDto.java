package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.jeecg.common.system.vo.PageListVo;

import javax.validation.constraints.NotEmpty;

/**
 * @author lw
 * @date 2023-11-27
 */
@Data
@Accessors(chain = true)
public class PlayerInDto extends PageListVo {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "开始日期")
    @NotEmpty(message = "Cannot be empty")
    private String startTime;

    @ApiModelProperty(value = "结束日期")
    @NotEmpty(message = "Cannot be empty")
    private String endTime;
}
