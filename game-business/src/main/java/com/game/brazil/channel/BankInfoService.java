package com.game.brazil.channel;

import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;

public interface BankInfoService {

    /**
     * 获取代理的限额配置
     *
     * @param agentId   代理id
     * @param limitType 限制类型：1 银行卡、2 USDT
     * @return 限额配置
     */
    BrazilPayBankLimitInfo queryBankLimit(Long agentId, Integer limitType);

}
