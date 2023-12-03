package com.game.business.referral.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.system.vo.PageListVo;

/**
 * @author 13676
 * @date 2023/12/2
 */
@Data
public class PlayerRegistrationInDto extends PageListVo {

    @ApiModelProperty(value = "玩家账号")
    private String playerId;

    @ApiModelProperty(value = "有效玩家状态")
    private Boolean type;

}
