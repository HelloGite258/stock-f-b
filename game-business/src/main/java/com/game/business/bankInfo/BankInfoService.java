package com.game.business.bankInfo;

import com.game.business.bankInfo.dto.ChannelInfoOutDto;
import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankListInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayChannelInfo;

import java.util.List;

public interface BankInfoService {

    List<ChannelInfoOutDto> getChannelType(Integer type, Long agentId);

    List<QueryBankActiveOutDto> queryBankActiveList(Long agentId, String channelType);

    /**
     * 获取该银行是否充值可用
     *
     * @param agentId  代理id
     * @param bankName 银行名称
     * @return 是否可用
     */
    Boolean queryDepositBankAvailable(Long agentId, String bankName);

    /**
     * 获取该银行提现是否可用
     *
     * @param agentId  代理id
     * @param bankName 银行名称
     * @return 是否可用
     */
    Boolean queryWithdrawAvailable(Long agentId, String bankName);

    /**
     * 获取代理的限额配置
     *
     * @param agentId   代理id
     * @param limitType 限制类型：1 银行卡、2 USDT
     * @return 限额配置
     */
    BrazilPayBankLimitInfo queryBankLimit(Long agentId, Integer limitType);

    /**
     * 获取充值银行卡
     *
     * @return 充值银行卡
     */
    BrazilPayBankListInfo queryDepositBankInfo(QueryDepositBankInfoInDto dto);

}
