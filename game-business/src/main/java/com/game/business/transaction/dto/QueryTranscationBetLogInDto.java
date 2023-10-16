package com.game.business.transaction.dto;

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
    String startDate;//开始时间
    @NotBlank
    String endDate;//结束时间
    @NotNull
    Integer gameBrandId;//游戏品牌

    String gameBrandName;//游戏品牌名称
    Long playerId;//玩家id
    Long agentId;//代理id
}
