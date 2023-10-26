package com.game.business.transaction.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.system.vo.PageListVo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author Yu
 * date 2023-10-16 10:42
 * Version 1.0
 * @ClassName QueryTranscationCoinLogInDto
 * @Description TODO
 */
@Data
public class QueryTranscationBetLogInDto extends PageListVo {
    @NotBlank
    @ApiModelProperty(value = "开始时间")
    String startDate;//开始时间
    @NotBlank
    @ApiModelProperty(value = "结束时间")
    String endDate;//结束时间
    @NotNull
    @ApiModelProperty(value = "游戏品牌id")
    Integer gameBrandId;//游戏品牌

    @JsonIgnore
    String gameBrandName;//游戏品牌名称
    @JsonIgnore
    Long playerId;//玩家id
    @JsonIgnore
    Long agentId;//代理id

    @JsonIgnore
    String viewName;
    @JsonIgnore
    String playerAccount;
}
