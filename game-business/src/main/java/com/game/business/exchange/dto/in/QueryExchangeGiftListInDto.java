package com.game.business.exchange.dto.in;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.system.vo.PageListVo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author Yu
 * date 2023-10-17 17:37
 * Version 1.0
 * @ClassName QueryExchangeGiftListOutDto
 * @Description TODO
 */
@Data
public class QueryExchangeGiftListInDto extends PageListVo {
    @ApiModelProperty(value = "开始时间")
    String startDate;
    @ApiModelProperty(value = "结束时间")
    String endDate;

    @JsonIgnore
    Long playerId;
    @JsonIgnore
    Long agentId;

}
