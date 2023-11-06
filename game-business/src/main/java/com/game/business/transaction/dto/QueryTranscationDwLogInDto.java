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
 */
@Data
public class QueryTranscationDwLogInDto extends PageListVo {

    @ApiModelProperty(value = "查询类型 1.当天 2.昨天 3.近7天 4.近30天")
    Integer searchDay;

    @ApiModelProperty(value = "开始时间")
    @JsonIgnore
    String startDate;//开始时间

    @ApiModelProperty(value = "结束时间")
    @JsonIgnore
    String endDate;//结束时间


    @ApiModelProperty(value = "交易订单类型 1存款、2提现 3补分 4扣分 5转账 6充值红利 ")
    @NotNull
    Integer orderType;//交易类型 1存款、2提现

    @JsonIgnore
    Long playerId;//玩家id

    @JsonIgnore
    Long agentId;//代理id


    @JsonIgnore
    String viewName;//查询的视图名称

    @JsonIgnore
    Integer transferType;//部分福利的类型 为该字段
}
