package com.game.business.turntableRewards;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.turntableRewards.dto.RewardAmountListOutDto;
import com.game.business.turntableRewards.dto.RewardAmountOutDto;
import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
import com.game.business.turntableRewards.entity.TurntableRewards;
import com.game.business.turntableRewards.mapper.TurntableRewardsMapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Service
public class TurntableRewardsServiceImpl implements TurntableRewardsService {
    @Resource
    private GetActivitiesService getActivitiesService;
    @Resource
    private TurntableRewardsMapper turntableRewardsMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Override
    public RewardAmountOutDto getTurntableActivityRewardAmount() {
        RewardAmountOutDto turntableActivityOutDtoList = new RewardAmountOutDto();
        List<RewardAmountListOutDto> rewardAmountListOutDto = new ArrayList<>();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_TURNTABLE_REWARDS, ThreadLocalUserData.getAgent().getId(), 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            Integer rewardType = 1;
            RewardAmountListOutDto rewardAmountOutDto = new RewardAmountListOutDto();
            rewardAmountOutDto.setRewardType(-1);
            rewardAmountListOutDto.add(rewardAmountOutDto);

            rewardAmountOutDto = new RewardAmountListOutDto();
            rewardAmountOutDto.setRewardType(-2);
            rewardAmountListOutDto.add(rewardAmountOutDto);
            for (Object object : jsonArray) {
                rewardAmountOutDto = new RewardAmountListOutDto();
                rewardAmountOutDto.setRewardType(0);
                rewardAmountListOutDto.add(rewardAmountOutDto);
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                rewardAmountOutDto = new RewardAmountListOutDto();
                rewardAmountOutDto.setRewardAmount(new BigDecimal(map.get("rewardMoney").toString()));
                rewardAmountOutDto.setRewardType(rewardType);
                rewardAmountListOutDto.add(rewardAmountOutDto);
                rewardType++;
            }
            if (rewardAmountListOutDto.size() < 10) {
                for (int i = 0; i < 10 - rewardAmountListOutDto.size(); i++) {
                    rewardAmountOutDto = new RewardAmountListOutDto();
                    rewardAmountOutDto.setRewardType(-1);
                    rewardAmountListOutDto.add(rewardAmountOutDto);
                }
            }
            turntableActivityOutDtoList.setRewardHtml(brazilGameCarouseInfo.getDescription());
            turntableActivityOutDtoList.setRewardAmountListOutDto(rewardAmountListOutDto);
        }
        return turntableActivityOutDtoList;
    }

    @Override
    public TurntableRewardsOutDto getShakeNumber() {
        TurntableRewardsOutDto turntableRewardsOutDto = turntableRewardsMapper.getShakeNumber(ThreadLocalUserData.getUser().getPlayerId(), ThreadLocalUserData.getAgent().getId());
        if (turntableRewardsOutDto == null) {
            turntableRewardsOutDto = new TurntableRewardsOutDto();
            turntableRewardsOutDto.setOrderNumber(1);
        }
        return turntableRewardsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TurntableRewardsOutDto getShake() {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        Long agentId = ThreadLocalUserData.getAgent().getId();
        TurntableRewardsOutDto turntableRewardsOutDto = new TurntableRewardsOutDto();
        TurntableRewards turntableRewards = turntableRewardsMapper.getTurntableRewards(playerId, agentId);
        if (turntableRewards != null) {
            if (turntableRewards.getOrderNumber() == null || !(turntableRewards.getOrderNumber() > 0)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1098);
            }
            if (turntableRewards.getComplianceStatus()) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1099);
            }
            //随机中奖金额
            Integer startingAmount;
            //随机中奖金额最大值
            BigDecimal drawRequiredAmount = (turntableRewards.getRewardAmount().subtract(turntableRewards.getWinningAmount())).multiply(new BigDecimal(100));
            if ((turntableRewards.getStopOrderNumber() + 1) >= turntableRewards.getMumNumber()) {
                startingAmount = drawRequiredAmount.intValue();
            } else {
                startingAmount = ThreadLocalRandom.current().nextInt(1, drawRequiredAmount.intValue() - turntableRewards.getMumNumber() + turntableRewards.getStopOrderNumber());
            }
            //中奖金额
            BigDecimal requiredAmount = new BigDecimal(startingAmount).divide(new BigDecimal(100));
            Boolean complianceStatus = false;
            //当前奖励金额
            BigDecimal winningAmount = turntableRewards.getWinningAmount().add(requiredAmount);
            if (winningAmount.compareTo(turntableRewards.getRewardAmount()) > -1) {
                complianceStatus = true;
            }
            turntableRewardsMapper.getTurntableRewardsUpdate(turntableRewards.getId(), winningAmount, complianceStatus);
            //当前奖励金额
            turntableRewardsOutDto.setWinningAmount(winningAmount);
            //中奖金额
            turntableRewardsOutDto.setRequiredAmount(requiredAmount);
            //摇奖次数
            turntableRewardsOutDto.setOrderNumber(turntableRewards.getOrderNumber() - 1);
            //提现目标金额
            turntableRewardsOutDto.setRewardAmount(turntableRewards.getRewardAmount());
            //奖励类型
            turntableRewardsOutDto.setRewardType(0);
        } else {
            BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_TURNTABLE_REWARDS, agentId, 1);
            if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
                List<Integer> aList = new ArrayList<>();
                Integer a = 0;
                JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
                while (a <= jsonArray.size()) {
                    for (int i = jsonArray.size() - a; i > 0; i--) {
                        aList.add(a);
                    }
                    a++;
                }
                Integer randomNum = ThreadLocalRandom.current().nextInt(0, aList.size());
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(jsonArray.get(aList.get(randomNum))), new TypeReference<Map<String, Object>>() {
                });
                //第一次摇奖随机中奖金额
                Double startingAmount = ThreadLocalRandom.current().nextDouble(Double.parseDouble(map.get("minimumStartingAmount").toString()), Double.parseDouble(map.get("maximumStartingAmount").toString()));
                //中奖金额减去免费次数
                startingAmount = startingAmount - (Double.parseDouble(map.get("freeFrequency").toString()) * 2);
                //中奖金额
                BigDecimal winningAmount = new BigDecimal(startingAmount).setScale(2, BigDecimal.ROUND_CEILING);
                //摇奖次数
                Integer freeFrequency = Integer.parseInt(map.get("freeFrequency").toString());
                //获奖需要达到的摇奖次数
                Integer mumNumber = ThreadLocalRandom.current().nextInt(Integer.parseInt(map.get("minimumNumber").toString()), Integer.parseInt(map.get("maximumNumber").toString())) + freeFrequency;
                //目标金额
                BigDecimal rewardMoney = new BigDecimal(map.get("rewardMoney").toString());
                //奖励数据记录添加
                turntableRewardsMapper.getShake(playerId, agentId, winningAmount, freeFrequency, rewardMoney, mumNumber);
                //中奖金额
                turntableRewardsOutDto.setRequiredAmount(winningAmount);
                //摇奖次数
                turntableRewardsOutDto.setOrderNumber(freeFrequency);
                //当前奖励金额
                turntableRewardsOutDto.setWinningAmount(winningAmount);
                //提现目标金额
                turntableRewardsOutDto.setRewardAmount(rewardMoney);
                //奖励类型
                turntableRewardsOutDto.setRewardType(aList.get(randomNum) + 1);
            }
        }
        return turntableRewardsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getWithdrawal() {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        Long agentId = ThreadLocalUserData.getAgent().getId();
        TurntableRewards turntableRewards = turntableRewardsMapper.getTurntableRewards(playerId, agentId);
        if (turntableRewards == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        if (!turntableRewards.getComplianceStatus()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
        }
        if (turntableRewards.getWithdrawalStatus()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
        }
        turntableRewardsMapper.updateById(turntableRewards.getId());
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setTransactionId(turntableRewards.getId().toString());
        opPlayerBalanceInDto.setPlayerId(playerId);
        opPlayerBalanceInDto.setAgentId(agentId);
        opPlayerBalanceInDto.setOpAmount(turntableRewards.getRewardAmount());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_TURNTABLE_REWARDS);
        opPlayerBalanceInDto.setOperator("Lottery Activities");
        opPlayerBalanceInDto.setOperateSource("Collection Time " + df.format(new Date()) + " " + turntableRewards.getId());
        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
    }
}
