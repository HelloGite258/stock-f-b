package com.game.business.rebateConfiguration;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.rebateConfiguration.dto.RebateBenefitInfoDto;
import com.game.business.rebateConfiguration.dto.RebateConfigurationAwardDto;
import com.game.business.rebateConfiguration.dto.RebateConfigurationDto;
import com.game.business.rebateConfiguration.mapper.RebateConfigurationMapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.TimeQueryUtil;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVipRebateConfiguration;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilVipRebateConfigurationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
public class RebateConfigurationServiceImpl implements RebateConfigurationService {

    @Resource
    private BrazilVipRebateConfigurationMapper brazilVipRebateConfigurationMapper;

    @Resource
    private RebateConfigurationMapper rebateConfigurationMapper;

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Override
    public RebateConfigurationAwardDto rebateConfigurationConfig(Long agentId) {
        RebateConfigurationAwardDto rebateConfigurationAwardDto = new RebateConfigurationAwardDto();
        try {
            QueryPlayerPageListOutDto queryPlayerPageListOutDto = ThreadLocalUserData.getUser().getPlayerInfo();
            getVipLevelConfig(rebateConfigurationAwardDto, agentId, queryPlayerPageListOutDto);
        } catch (Exception e) {
            getVipLevelConfig(rebateConfigurationAwardDto, agentId, null);
        }
        return rebateConfigurationAwardDto;
    }

    @Override
    @Transactional
    public void rebateConfigurationReceive(Long agentId) {
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_UPGRADE_REWARDS, agentId, 0);
        //获取玩家Id
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        //获取昨日日期
        String sumDate = TimeQueryUtil.timeQuery(2).getStartTime();
        //获取玩家投注返奖
        RebateBenefitInfoDto rebateBenefitInfoDto = rebateConfigurationMapper.rebateConfigurationReceive(agentId, playerId, sumDate);
        if (rebateBenefitInfoDto.getReferralAmount().compareTo(BigDecimal.ZERO) < 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }

        //获取当前VIP的打码倍数
        LambdaQueryWrapper<BrazilPlayerVipInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(BrazilPlayerVipInfo::getRate);
        wrapper.eq(BrazilPlayerVipInfo::getAgentId, agentId);
        wrapper.eq(BrazilPlayerVipInfo::getVipLevel, ThreadLocalUserData.getUser().getPlayerInfo().getStatus());
        BrazilPlayerVipInfo brazilPlayerVipInfo = brazilPlayerVipInfoMapper.selectOne(wrapper);

        //设置订单id
        String txId = MD5Util.MD5Encode(playerId + ":" + new Date().getTime(), "utf8");
        BigDecimal rewardAmount = rebateBenefitInfoDto.getReferralAmount();
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setAgentId(agentId);
        opPlayerBalanceInDto.setPlayerId(playerId);
        opPlayerBalanceInDto.setOpAmount(rewardAmount);
        opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
        opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_BETTING_REBATE);
        opPlayerBalanceInDto.setOperator("VIP Betting Rebate Activity");
        opPlayerBalanceInDto.setOperateSource("Total bets " + rebateBenefitInfoDto.getAmount());
        opPlayerBalanceInDto.setTransactionId(txId);
        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
        //金币 修改余额
        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        if (brazilPlayerVipInfo.getRate().compareTo(BigDecimal.ZERO) > 0) {
            //增加打码
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    agentId,
                    playerId,
                    rewardAmount,
                    BigDecimal.ZERO,
                    brazilPlayerVipInfo.getRate(),
                    WelfareConstants.WELFARE_TYPE_UPGRADE_REWARDS,
                    false);
        }
        //修改领取状态
        rebateConfigurationMapper.rebateConfigurationUpdate(agentId, playerId, sumDate);
    }

    /**
     * 投注返奖配置信息转换
     *
     * @param agentId                   代理Id
     * @param queryPlayerPageListOutDto 玩家信息
     * @return 投注返奖配置信息dto
     */
    private void getVipLevelConfig(RebateConfigurationAwardDto rebateConfigurationAwardDto, Long agentId, QueryPlayerPageListOutDto queryPlayerPageListOutDto) {

        List<BrazilVipRebateConfiguration> brazilVipRebateConfigurations = getBrazilVipRebateConfig(agentId);

        Map<String, String> map = new HashMap();
        Map<Integer, List<BigDecimal>> map1 = new HashMap<>();
        brazilVipRebateConfigurations.forEach(item -> {
            if (!map.containsKey(item.getCategoryName())) {
                map.put(item.getCategoryName(), item.getCategoryName());
            }
            if (map1.containsKey(item.getVipLevel())) {
                List<BigDecimal> rebateConfigurationDto = map1.get(item.getVipLevel());
                rebateConfigurationDto.add(item.getReferralOdds());
            } else {
                List<BigDecimal> rebateConfigurationDto = new ArrayList<>();
                rebateConfigurationDto.add(item.getReferralOdds());
                map1.put(item.getVipLevel(), rebateConfigurationDto);
            }
        });
        for (String categoryName : map.keySet()) {
            rebateConfigurationAwardDto.getCategoryName().add(categoryName);
        }
        for (Integer vipLevel : map1.keySet()) {
            RebateConfigurationDto rebateConfigurationDto = new RebateConfigurationDto();
            rebateConfigurationDto.setVipLevel(vipLevel);
            rebateConfigurationDto.setReferralOdds(map1.get(vipLevel));
            rebateConfigurationAwardDto.getRebateConfigurationDto().add(rebateConfigurationDto);
        }
        if (queryPlayerPageListOutDto != null) {
            RebateBenefitInfoDto rebateConfigurationReceive = rebateConfigurationMapper.rebateConfigurationReceive(agentId, queryPlayerPageListOutDto.getId(), TimeQueryUtil.timeQuery(1).getStartTime());
            rebateConfigurationAwardDto.setRewardMoney(rebateConfigurationReceive.getReferralAmount());
            rebateConfigurationAwardDto.setBetAmount(rebateConfigurationReceive.getAmount());
        }

    }

    /**
     * 获取投注返奖配置信息
     *
     * @param agentId 代理Id
     * @return 投注返奖配置信息
     */
    private List<BrazilVipRebateConfiguration> getBrazilVipRebateConfig(Long agentId) {
        LambdaQueryWrapper<BrazilVipRebateConfiguration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrazilVipRebateConfiguration::getAgentId, agentId);
        wrapper.orderByAsc(BrazilVipRebateConfiguration::getVipLevel);
        return brazilVipRebateConfigurationMapper.selectList(wrapper);
    }

}
