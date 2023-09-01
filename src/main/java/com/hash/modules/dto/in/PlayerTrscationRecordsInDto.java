package com.hash.modules.dto.in;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author Yu
 * date 2023-04-06 23:42
 * Version 1.0
 * @ClassName PlayerTrscationRecordsInDto
 * @Description TODO
 */
@Data
public class PlayerTrscationRecordsInDto {

    Integer type;//查询类型 1充值 2提现
    Integer pageNo;
    Integer pageSize;

    @ApiModelProperty(hidden = true)
    Integer playerId;//不需要前端传入
}
