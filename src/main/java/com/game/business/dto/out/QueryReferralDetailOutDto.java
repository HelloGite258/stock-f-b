package com.game.business.dto.out;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-05-27 12:08
 * Version 1.0
 * @ClassName QueryReferralDetailOutDto
 * @Description TODO
 */
@Data
public class QueryReferralDetailOutDto {
    String subPlayerAccount;//下级玩家账号
    Integer level;//等级
    BigDecimal referralAmount;//分佣总计金额
}
