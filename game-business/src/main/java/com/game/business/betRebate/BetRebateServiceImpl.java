package com.game.business.betRebate;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONArray;
import com.game.business.betRebate.dto.BetRebateInDto;
import com.game.business.betRebate.dto.BetRebateOutDto;
import com.game.business.betRebate.mapper.BetRebateMapper;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import com.game.utils.TimeQueryUtil;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.depositBonus.DepositBonusParametersDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class BetRebateServiceImpl implements BetRebateService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Resource
    private BetRebateMapper betRebateMapper;

    @Override
    public List<BetRebateOutDto> betRebateQuery(Long agentId) {
        List<BetRebateOutDto> pramList = null;
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_BET_REBATE, agentId, 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            //参数列表
            pramList = JSONArray.parseArray(brazilGameCarouseInfo.getParams(), BetRebateOutDto.class);
            try {
                QueryPlayerPageListOutDto queryPlayerPageListOutDto = ThreadLocalUserData.getUser().getPlayerInfo();
                depositBonusOutJson(pramList, brazilGameCarouseInfo, queryPlayerPageListOutDto, agentId);
            } catch (Exception e) {
                depositBonusOutJson(pramList, brazilGameCarouseInfo, null, agentId);
            }
        }
        return pramList;
    }

    @Override
    @Transactional
    public void betRebateReceive(BetRebateInDto betRebateInDto, Long agentId) {
        //今日日期
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(1);
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_BET_REBATE, agentId, 1);
        //参数列表
        List<DepositBonusParametersDto> parmList = JSONArray.parseArray(brazilGameCarouseInfo.getParams(), DepositBonusParametersDto.class);
        DepositBonusParametersDto dto = parmList.get(betRebateInDto.getRewardLevel() - 1);
        if (dto == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        QueryPlayerPageListOutDto queryPlayerPageListOutDto = ThreadLocalUserData.getUser().getPlayerInfo();
        //当日投注
        BigDecimal bettingToday = betRebateMapper.getBettingToday(agentId, queryPlayerPageListOutDto.getId(), timeQuery.getStartTime());
        if (bettingToday.compareTo(dto.getDepositAmountLimit()) > -1) {
            //判断玩家领取次数
            Integer clickNum = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouse(brazilGameCarouseInfo.getActivityType(), betRebateInDto.getRewardLevel(), queryPlayerPageListOutDto.getId(), timeQuery.getStartTime());
            if (clickNum > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
            }
            //判断同IP领取次数
            Integer clickNumByIp = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouseOfIp(brazilGameCarouseInfo.getActivityType(), betRebateInDto.getRewardLevel(), ThreadLocalUserData.getUserIp(), timeQuery.getStartTime(), agentId);
            if (clickNumByIp > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
            }
            //设置订单id
            String txId = MD5Util.MD5Encode(queryPlayerPageListOutDto.getId() + ":" + new Date().getTime(), "utf8");
            BigDecimal rewardAmount = dto.getRewardMoney();
            OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
            opPlayerBalanceInDto.setAgentId(agentId);
            opPlayerBalanceInDto.setPlayerId(queryPlayerPageListOutDto.getId());
            opPlayerBalanceInDto.setOpAmount(rewardAmount);
            opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
            opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
            opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_BET_REBATE);
            opPlayerBalanceInDto.setOperator("Daily Player Bet Rebate Activity");
            opPlayerBalanceInDto.setOperateSource("Total bets " + dto.getDepositAmountLimit());
            opPlayerBalanceInDto.setRewardLevel(betRebateInDto.getRewardLevel());
            opPlayerBalanceInDto.setTransactionId(txId);
            opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
            //金币 修改余额
            brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            if (dto.getBetAmountLimit().compareTo(BigDecimal.ZERO) > 0) {
                //增加打码
                verificationOfWithdrawalLogService.upVerificationOfWithdrawal(agentId,
                        queryPlayerPageListOutDto.getId(),
                        rewardAmount,
                        BigDecimal.ZERO,
                        dto.getBetAmountLimit(),
                        WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_BET_REBATE,
                        false);
            }
        }
    }

    /**
     * 活动参数处理
     *
     * @param pramList                  活动参数集合
     * @param brazilGameCarouseInfo     活动信息
     * @param queryPlayerPageListOutDto 玩家信息
     * @param agentId                   代理ID
     */
    private void depositBonusOutJson(List<BetRebateOutDto> pramList, BrazilGameCarouseInfo brazilGameCarouseInfo, QueryPlayerPageListOutDto queryPlayerPageListOutDto, Long agentId) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(1);
        if (pramList != null && pramList.size() > 0) {
            //当日投注
            BigDecimal bettingToday = betRebateMapper.getBettingToday(agentId, queryPlayerPageListOutDto.getId(), timeQuery.getStartTime());
            Integer rewardLevel = 1;
            for (BetRebateOutDto betRebateOutDto : pramList) {
                betRebateOutDto.setRewardLevel(rewardLevel);
                if (queryPlayerPageListOutDto != null && bettingToday.compareTo(betRebateOutDto.getDepositAmountLimit()) > -1) {
                    //投注状态
                    betRebateOutDto.setBindingStatus(true);
                    //判断玩家领取次数
                    Integer clickNum = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouse(brazilGameCarouseInfo.getActivityType(), rewardLevel, queryPlayerPageListOutDto.getId(), timeQuery.getStartTime());
                    if (clickNum > 0) {
                        //领取状态
                        betRebateOutDto.setClaimStatus(true);
                    }
                }
                rewardLevel++;
            }
        }
    }
}
