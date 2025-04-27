package com.game.brazil.son.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserSonDetailOutDto {
    Long sonId;
    Integer vipLevel;
    String registerTime;
    String loginTime;
    //0正常 其他禁用
    Integer lockFlag;
    //总下注金额
    BigDecimal totalBet;
    //给代理产生的佣金总额
    BigDecimal commissionGenerated;
    //收益 充值-提现
    BigDecimal netProfit;
    //账户余额
    BigDecimal currentBalance;
    //是否活跃-3天内登录过
    Boolean activeStatus;
}
