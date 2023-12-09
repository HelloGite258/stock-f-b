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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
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
    public List<BindRewardsOutDto> bindRewardsQuery(Long agentId) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        List<BindRewardsOutDto> bindRewardsOutDtoList = new ArrayList<>();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, agentId);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                BindRewardsOutDto bindRewardsOutDto = new BindRewardsOutDto();
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                String signInDay = map.get("signInDay").toString();
                Integer rewardLevel = Integer.valueOf(signInDay);
                Long claimStatus = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                        .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                        .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, brazilPlayerInfo.getId())
                        .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, brazilPlayerInfo.getAgentId())
                        .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType()));
                if (claimStatus > 0) {
                    bindRewardsOutDto.setClaimStatus(true);
                }
                //判断手机绑定状态
                if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_PHONE.equals(signInDay)) {
                    if (StringUtils.isNotBlank(brazilPlayerInfo.getMobile())) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }

                //判断邮箱绑定状态
                if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_EMAIL.equals(signInDay)) {
                    if (StringUtils.isNotBlank(brazilPlayerInfo.getMailAddress())) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }

                //判断Telegram绑定状态
                if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_TELEGRAM.equals(signInDay)) {
                    if (StringUtils.isNotBlank(brazilPlayerInfo.getTelegram())) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }

                //判断银行卡绑定状态
                if (StringUtils.isNotBlank(signInDay) && BrazilConstants.BIND_REWARDS_TYPE_BANK_CARD.equals(signInDay)) {
                    Long integer = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, agentId)
                            .eq(BrazilPlayerAttachBankInfo::getPlayerId, brazilPlayerInfo.getId()));
                    if (integer > 0L) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }
                bindRewardsOutDto.setActivityType(signInDay);
                bindRewardsOutDto.setRewardAmount(new BigDecimal(map.get("rewardMoney").toString()));
                bindRewardsOutDtoList.add(bindRewardsOutDto);
            }
        }
        return bindRewardsOutDtoList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRewardsCollection(BindRewardsInDto bindRewardsInDto) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, bindRewardsInDto.getAgentId());
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            //判断是否为限时活动并在有效时间内
            if (BrazilConstants.ES_LIMITED_TIME_ACTIVITIES.equals(brazilGameCarouseInfo.getTimeLimitType())) {
                Date date = new Date();
                if (!(brazilGameCarouseInfo.getTimeLimitStartDate() != null && brazilGameCarouseInfo.getTimeLimitEndDate() != null &&
                        date.compareTo(brazilGameCarouseInfo.getTimeLimitStartDate()) > 0 && date.compareTo(brazilGameCarouseInfo.getTimeLimitEndDate()) < 0)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
                }
            }
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());

            for (Object object : jsonArray) {
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                String signInDay = map.get("signInDay").toString();
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals(bindRewardsInDto.getActivityType())) {
                    Integer rewardLevel = Integer.valueOf(signInDay);
                    String bindingType = "";
                    if (BrazilConstants.BIND_REWARDS_TYPE_PHONE.equals(signInDay)) {
                        if (StringUtils.isBlank(brazilPlayerInfo.getMobile())) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                        }
                        bindingType = "Phone";
                    }
                    if (BrazilConstants.BIND_REWARDS_TYPE_EMAIL.equals(signInDay)) {
                        if (StringUtils.isBlank(brazilPlayerInfo.getMailAddress())) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                        }
                        bindingType = "Email";
                    }
                    if (BrazilConstants.BIND_REWARDS_TYPE_TELEGRAM.equals(signInDay)) {
                        if (StringUtils.isBlank(brazilPlayerInfo.getTelegram())) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                        }
                        bindingType = "Telegram";
                    }
                    if (BrazilConstants.BIND_REWARDS_TYPE_BANK_CARD.equals(signInDay)) {
                        Long integer = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                                .eq(BrazilPlayerAttachBankInfo::getAgentId, brazilPlayerInfo.getAgentId())
                                .eq(BrazilPlayerAttachBankInfo::getPlayerId, brazilPlayerInfo.getId()));
                        if (integer <= 0L) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                        }
                        bindingType = "Bank Card";
                    }
                    //判断是否已经领取
                    BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                            .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel, rewardLevel)
                            .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, brazilPlayerInfo.getId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, brazilPlayerInfo.getAgentId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType()));
                    if (brazilWelfareDeliveryLogsEntity != null && BrazilConstants.ES_CLAIM_STATUS_IS.equals(brazilWelfareDeliveryLogsEntity.getStatus())) {
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
                    }

                    OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                    BigDecimal rewardAmount = new BigDecimal(map.get("rewardMoney").toString());
                    opPlayerBalanceInDto.setAgentId(bindRewardsInDto.getAgentId());
                    opPlayerBalanceInDto.setPlayerId(brazilPlayerInfo.getId());
                    opPlayerBalanceInDto.setOpAmount(rewardAmount);
                    opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_ADD_BIND);
                    opPlayerBalanceInDto.setOperator("Bind Gift Package");
                    opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
                    opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
                    opPlayerBalanceInDto.setOperateSource("Bind" + bindingType);
                    opPlayerBalanceInDto.setTransactionId(brazilPlayerInfo.getAccountId() + brazilGameCarouseInfo.getId() + signInDay);
                    opPlayerBalanceInDto.setRewardLevel(rewardLevel);
                    opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                    //金币 福利日志 修改余额
                    brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                    //增加打码
                    verificationOfWithdrawalLogService.upVerificationOfWithdrawal(brazilPlayerInfo.getAgentId(), brazilPlayerInfo.getId(),
                            BigDecimal.ZERO, rewardAmount, BigDecimal.ZERO, new BigDecimal(map.get("betAmountLimit").toString()), null,false);
                }
            }
        }

    }
}
