package com.game.business.deposit;

import com.game.business.deposit.dto.DepositInDto;
import com.game.business.player.dto.PlayerRedisEntity;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.PlayerLoginUtils;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilTranscationLogInfoMapper;

import javax.annotation.Resource;

public class DepositServiceImpl implements DepositService {

    @Resource
    BrazilTranscationLogInfoMapper transcationLogInfoMapper;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    /**
     * 玩家充值
     *
     * @param deposit
     * @return
     */
    @Override
    public Object submitDeposit(DepositInDto deposit) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        BrazilTranscationLogInfo logInfo = new BrazilTranscationLogInfo();
        logInfo.setAgentId(agent.getId());
        BrazilPlayerInfo player = brazilPlayerInfoMapper.queryByVcustId(ThreadLocalUserData.getUser().getVCustId());
        PlayerLoginUtils.verifyPlayerStatus(player);
        logInfo.setPlayerAccount(player.getAccountId());
        logInfo.setPlayerId(player.getId());
        logInfo.setOperateAmount(deposit.getDepositAmount());
        logInfo.setOperateStatus(0);
        logInfo.setOperateSourceBank(deposit.getBankName());
        logInfo.setOperateSourceBankAccountName(deposit.getRealName());
        logInfo.setOperateSourceBankAccountNum(deposit.getBankCode());
        logInfo.setOrderType(1);
        return null;
    }
}
