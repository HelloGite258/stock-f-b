package com.game.business.depositBonus;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.depositBonus.dto.DepositBonusOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.dayDeposit.DayDepositParamLevellDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 额外首存红利
 *
 * @author Annd
 * date 2024-02-28
 * Version 1.0
 */
@Service
public class DepositBonusServiceImpl implements DepositBonusService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    public List<DepositBonusOutDto> depositBonusQuery(Long agentId) {
        List<DepositBonusOutDto> parmList = null;
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS, agentId, 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            //参数列表
            parmList = JSONArray.parseArray(brazilGameCarouseInfo.getParams(), DepositBonusOutDto.class);
            try {
                Long playerId = ThreadLocalUserData.getUser().getPlayerId();
                depositBonusOutJson(parmList, agentId, playerId, brazilGameCarouseInfo);
            } catch (Exception e) {

            }
        }
        return parmList;
    }

    @Override
    @Transactional
    public void depositBonusReceive(Long agentId) {
        //活动获取
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS, agentId, 0);

        //参数列表
        List<DayDepositParamLevellDto> parmList = JSONArray.parseArray(brazilGameCarouseInfo.getParams(), DayDepositParamLevellDto.class);
        if (parmList == null || parmList.size() == 0) {
            return;
        }
        //玩家ID
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity> wrapper = new LambdaQueryWrapper();
        wrapper.eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId);
        wrapper.eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerId);
        wrapper.eq(BrazilWelfareDeliveryLogsEntity::getStatus, 0);
        wrapper.eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS);
        wrapper.last(" for update ");
        //福利日志
        BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(wrapper);
        if (brazilWelfareDeliveryLogsEntity == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        DayDepositParamLevellDto dto = parmList.get(brazilWelfareDeliveryLogsEntity.getRewardLevel() - 1);
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        //操作金额
        BigDecimal rewardAmount = brazilWelfareDeliveryLogsEntity.getOperateAmount();
        opPlayerBalanceInDto.setAgentId(agentId);
        opPlayerBalanceInDto.setPlayerId(playerId);
        opPlayerBalanceInDto.setOpAmount(rewardAmount);
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_DEPOSIT_DEPOSIT_BONUS);
        opPlayerBalanceInDto.setOperator("Extra First Deposit Bonus");
        opPlayerBalanceInDto.setOperateSource("First Deposit Bonus " + dto.getDepositAmountLimit());
        opPlayerBalanceInDto.setTransactionId(brazilWelfareDeliveryLogsEntity.getTxid());
        //金币 修改余额
        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        //增加打码
        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(agentId,
                playerId,
                rewardAmount,
                BigDecimal.ZERO,
                dto.getBetAmountLimit(),
                WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FIRST_DEPOSIT_BONUS,
                false);
        brazilWelfareDeliveryLogsEntity.setStatus(1);
        brazilWelfareDeliveryLogsEntity.setClickTime(LocalDateTime.now());
        welfareDeliveryLogsMapper.updateById(brazilWelfareDeliveryLogsEntity);
    }

    private void depositBonusOutJson(List<DepositBonusOutDto> parmList, Long agentId, Long playerId, BrazilGameCarouseInfo brazilGameCarouseInfo) {
        if (parmList != null && parmList.size() > 0 && playerId != null) {
            LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity> wrapper = new LambdaQueryWrapper();
            wrapper.eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId);
            wrapper.eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerId);
            wrapper.eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType());
            BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(wrapper);
            if (brazilWelfareDeliveryLogsEntity != null) {
                DepositBonusOutDto bonusParametersDto = parmList.get(brazilWelfareDeliveryLogsEntity.getRewardLevel() - 1);
                bonusParametersDto.setBindingStatus(true);
                if (brazilWelfareDeliveryLogsEntity.getStatus() != 0) {
                    parmList.forEach(item -> item.setClaimStatus(true));
                }
            }
        }
    }
}
