package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Yu
 * date 2023-04-06 23:44
 * Version 1.0
 * @ClassName PlayerTrscationRecordsOutDto
 * @Description TODO
 */
@Data
public class PlayerTrscationRecordsOutDto {
    String currency;//货币类型
    String address;//地址
    LocalDateTime transcationTime;//交易时间
    BigDecimal amount;//金额
    Integer status;//交易状态
}
