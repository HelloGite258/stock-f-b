package com.game.business.dayDeposit;

import com.game.business.carouse.dto.out.DayDepositQueryOutDto;
import com.game.business.dayDeposit.dto.DayDepositInDto;
import com.game.business.dayDeposit.dto.DayDepositOutDto;
import com.game.business.dayDeposit.dto.RechargeCommissionOutDto;

import java.util.List;

/**
 * @author lw 2023-11-13
 * 每日充值奖励
 */
public interface DayDepositService {
    /**
     * 获取每日充值奖励
     * @param agentId 代理id
     * @return DayDepositOutDto 返回充值奖励集合
     */
    DayDepositQueryOutDto dayDepositQuery(Long agentId);

    /**
     * 领取每日充值奖励
     * @param dayDepositInDto 充值奖励传参实体类
     */
    void dayDepositCollection(DayDepositInDto dayDepositInDto);

    /**
     * 获取充值返佣活动信息
     * @param agentId 代理ID
     * @return RechargeCommissionOutDto 返回充值返佣活动配置信息
     */
    RechargeCommissionOutDto rechargeCommissionQuery(Long agentId);
}
