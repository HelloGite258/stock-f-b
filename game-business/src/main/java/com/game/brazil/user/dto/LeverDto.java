package com.game.brazil.user.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2025/4/6
 */
@Data
public class LeverDto {
    private Long id;
    private Integer vip_lever;
    private BigDecimal up_bouns;//升级奖励
    private BigDecimal need_game;//升级所需流水
    private BigDecimal need_deposit;//升级所需充值
    private BigDecimal day_send;//天奖励
    private BigDecimal week_send;//周奖励
    private BigDecimal month_send;//月奖励
    private Integer limit_num;//提现次数
    private BigDecimal withdraw_max;//最大提现
}
