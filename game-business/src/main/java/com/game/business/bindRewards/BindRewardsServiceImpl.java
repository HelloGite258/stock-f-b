package com.game.business.bindRewards;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bindRewards.dto.BindRewardsInDto;
import com.game.business.bindRewards.dto.BindRewardsOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerAttachBankInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Map;

/**
 * @author lw 2023-11-12
 */
@Service
public class BindRewardsServiceImpl implements BindRewardsService {

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    private GetActivitiesService getActivitiesService;

    @Override
    public BindRewardsOutDto bindRewardsQuery(Long agentId) {
        BindRewardsOutDto bindRewardsOutDto = new BindRewardsOutDto();
        try {
            BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
            bindRewardsJson(bindRewardsOutDto, agentId, brazilPlayerInfo);
        } catch (Exception e) {
            bindRewardsJson(bindRewardsOutDto, agentId, null);
        }
        return bindRewardsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRewardsCollection(BindRewardsInDto bindRewardsInDto) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, bindRewardsInDto.getAgentId(), 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                String signInDay = map.get("signInDay").toString();
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals(bindRewardsInDto.getActivityType())) {
                    Integer rewardLevel = Integer.valueOf(signInDay);
                    String bindingType;
                    switch (signInDay) {
                        case BrazilConstants.BIND_REWARDS_TYPE_PHONE:
                            if (StringUtils.isBlank(brazilPlayerInfo.getMobile()) && brazilPlayerInfo.getMobile().length() < 4) {
                                throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                            }
                            bindingType = "Phone";
                            break;
                        case BrazilConstants.BIND_REWARDS_TYPE_EMAIL:
                            if (StringUtils.isBlank(brazilPlayerInfo.getMailAddress())) {
                                throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                            }
                            bindingType = "Email";
                            break;
                        case BrazilConstants.BIND_REWARDS_TYPE_TELEGRAM:
                            if (StringUtils.isBlank(brazilPlayerInfo.getTelegram())) {
                                throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                            }
                            bindingType = "Telegram";
                            break;
                        case BrazilConstants.BIND_REWARDS_TYPE_BANK_CARD:
                            Long integer = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                    .eq(BrazilPlayerAttachBankInfo::getAgentId, bindRewardsInDto.getAgentId())
                                    .eq(BrazilPlayerAttachBankInfo::getPlayerId, brazilPlayerInfo.getId()));
                            if (integer <= 0L) {
                                throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                            }
                            bindingType = "Bank Card";
                            break;
                        default:
                            continue;
                    }
                    appLogTable(rewardLevel, brazilPlayerInfo.getId(), bindRewardsInDto.getAgentId(),
                            brazilPlayerInfo.getAccountId(),
                            brazilGameCarouseInfo.getActivityType(), map.get("rewardMoney").toString(),
                            bindingType, brazilGameCarouseInfo.getId(), signInDay, map.get("betAmountLimit").toString(), ThreadLocalUserData.getUserIp());
                }
            }
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appDownloadReward() {
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        if (playerRedisEntity.getPlayerInfo().getTotalin() != null && playerRedisEntity.getPlayerInfo().getTotalin().compareTo(new BigDecimal("0")) > 0) {
            Long agentId = ThreadLocalUserData.getAgent().getId();
            BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, agentId, 1);
            if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
                JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
                for (Object object : jsonArray) {
                    Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                    });
                    String signInDay = map.get("signInDay").toString();
                    if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_BANK_DOWNLOAD.equals(signInDay)) {
                        Integer rewardLevel = Integer.valueOf(signInDay);
                        String bindingType = "App Download Reward";
                        appLogTable(rewardLevel, playerRedisEntity.getPlayerId(), agentId,
                                playerRedisEntity.getAccountId(), brazilGameCarouseInfo.getActivityType(),
                                map.get("rewardMoney").toString(), bindingType, brazilGameCarouseInfo.getId(),
                                signInDay, map.get("betAmountLimit").toString(), ThreadLocalUserData.getUserIp());
                    }
                }
            }
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1074);
        }
    }

    /**
     * @param rewardLevel             领取等级
     * @param playerId                玩家ID
     * @param agentId                 代理ID
     * @param accountId               玩家账号
     * @param activityType            活动类型
     * @param rewardMoney             操作金额
     * @param bindingType             操作来源
     * @param brazilGameCarouseInfoId 活动ID
     * @param signInDay               具体操作
     * @param betAmountLimit          打码倍数
     */
    private void appLogTable(Integer rewardLevel, Long playerId, Long agentId, String accountId, Integer activityType, String rewardMoney,
                             String bindingType, Long brazilGameCarouseInfoId, String signInDay, String betAmountLimit, String ip) {
        //同IP限制
        Long ipCount = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                .eq(BrazilWelfareDeliveryLogsEntity::getClickIp, ip)
                .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId)
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, activityType)
                .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
        if (ipCount > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
        } else {
            //判断是否已经领取
            ipCount = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                    .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                    .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerId)
                    .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId)
                    .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, activityType)
                    .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
            if (ipCount > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
            }
        }
        BigDecimal rewardAmount = new BigDecimal(rewardMoney);
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setAgentId(agentId);
        opPlayerBalanceInDto.setPlayerId(playerId);
        opPlayerBalanceInDto.setOpAmount(rewardAmount);
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_ADD_BIND);
        opPlayerBalanceInDto.setOperator("Bind Gift Package");
        opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfoId);
        opPlayerBalanceInDto.setCarouseType(activityType);
        opPlayerBalanceInDto.setOperateSource("Bind " + bindingType);
        opPlayerBalanceInDto.setTransactionId(accountId + brazilGameCarouseInfoId + signInDay);
        opPlayerBalanceInDto.setRewardLevel(rewardLevel);
        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
        //金币 福利日志 修改余额
        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        //增加打码
        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                agentId,
                playerId,
                rewardAmount,
                BigDecimal.ZERO,
                new BigDecimal(betAmountLimit),
                activityType,
                false);
    }

    private void bindRewardsJson(BindRewardsOutDto bindRewardsOutDto, Long agentId, BrazilPlayerInfo brazilPlayerInfo) {
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, agentId, 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            bindRewardsOutDto.setDescription(brazilGameCarouseInfo.getDescription());
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                BindRewardsOutDto.BindReward bindReward = new BindRewardsOutDto.BindReward();
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                String signInDay = map.get("signInDay").toString();
                //跳过APP下载奖励
                if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_BANK_DOWNLOAD.equals(signInDay)) {
                    continue;
                }
                if (brazilPlayerInfo != null) {
                    Integer rewardLevel = Integer.valueOf(signInDay);
                    //同IP领取次数
                    Long claimStatus = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                            .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                            .eq(BrazilWelfareDeliveryLogsEntity::getClickIp, ThreadLocalUserData.getUserIp())
                            .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId)
                            .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType())
                            .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
                    if (claimStatus > 0) {
                        bindReward.setClaimStatus(true);
                    } else {
                        //玩家领取次数
                        claimStatus = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                                .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, brazilPlayerInfo.getId())
                                .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId)
                                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType())
                                .eq(BrazilWelfareDeliveryLogsEntity::getStatus, BrazilConstants.ES_CLAIM_STATUS_IS));
                        if (claimStatus > 0) {
                            bindReward.setClaimStatus(true);
                        }
                    }
                    //判断手机绑定状态
                    if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_PHONE.equals(signInDay)) {
                        if (StringUtils.isNotBlank(brazilPlayerInfo.getMobile()) && brazilPlayerInfo.getMobile().length() > 3) {
                            bindReward.setBindingStatus(true);
                        }
                    }
                    //判断邮箱绑定状态
                    else if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_EMAIL.equals(signInDay)) {
                        if (StringUtils.isNotBlank(brazilPlayerInfo.getMailAddress())) {
                            bindReward.setBindingStatus(true);
                        }
                    }
                    //判断Telegram绑定状态
                    else if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_TELEGRAM.equals(signInDay)) {
                        if (StringUtils.isNotBlank(brazilPlayerInfo.getTelegram())) {
                            bindReward.setBindingStatus(true);
                        }
                    }
                    //判断银行卡绑定状态
                    else if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_BANK_CARD.equals(signInDay)) {
                        Long integer = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, agentId)
                                .eq(BrazilPlayerAttachBankInfo::getPlayerId, brazilPlayerInfo.getId()));
                        if (integer > 0L) {
                            bindReward.setBindingStatus(true);
                        }
                    }
                }
                bindReward.setActivityType(signInDay);
                bindReward.setRewardAmount(new BigDecimal(map.get("rewardMoney").toString()));
                bindRewardsOutDto.getBindRewards().add(bindReward);
            }
        }
    }
}
