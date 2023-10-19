package com.game.business.bankInfo;

import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankListInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;

import java.util.List;

public interface BankInfoService {

    List<QueryBankActiveOutDto> queryBankActiveList(Long agentId);

    /**
     * 获取该银行是否充值可用
     * @param agentId
     * @param bankName
     * @return
     */
    Boolean queryDepositBankAvailable(Long agentId,String bankName);

    /**
     * 获取代理的限额配置
     * @param agentId
     * @return
     */
    BrazilPayBankLimitInfo queryBankLimit(Long agentId, Integer limitType);

    /**
     * 获取充值银行卡
     * @return
     */
    BrazilPayBankListInfo queryDepositBankInfo(QueryDepositBankInfoInDto dto);

    /**
     * 根据卡号获取玩家信息
     * @param playerId
     * @param bankCode
     * @return
     */
    BrazilPlayerAttachBankInfo queryPlayerAttachBankInfo(Long playerId,String bankCode,String bankName);

}
