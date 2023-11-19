package com.game.business.transaction.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.system.vo.PageListVo;

import javax.validation.constraints.NotNull;

/**
 * @author Yu
 * date 2023-10-16 10:42
 * Version 1.0
 */
@Data
public class QueryTranscationBetLogInDto extends PageListVo {

    @ApiModelProperty(value = "查询类型 1.当天 2.昨天 3.近7天 4.近30天 默认当天")
    Integer searchDay;

    @ApiModelProperty(value = "查询具体日期 默认当天YYYY-MM-DD")
    String searchDate;

    @ApiModelProperty(value = "开始时间")
    @JsonIgnore
    String startDate;//开始时间

    @ApiModelProperty(value = "结束时间")
    @JsonIgnore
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
