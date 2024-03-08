package com.game.business.depositWheel;

import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.game.business.depositWheel.dto.DepositWheelOutDto;
import com.game.business.depositWheel.dto.LotteryInformationOutDto;
import com.game.business.depositWheel.dto.DepositTurntableRewardsOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.config.ThreadLocalUserData;
import com.game.probabilityRandom.ProbabilityRandomOutDto;
import com.game.utils.RandomUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;


@Service
public class DepositWheelServiceImpl implements DepositWheelService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Override
    public DepositWheelOutDto depositWheelQuery(Long agentId) {
        DepositWheelOutDto dto = new DepositWheelOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_WHEEL, ThreadLocalUserData.getAgent().getId(), 0);
        try {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            depositWheelJson(dto, brazilGameCarouseInfo, playerId);
        } catch (Exception e) {
            depositWheelJson(dto, brazilGameCarouseInfo, null);
        }
        return dto;
    }

    @Override
    public DepositTurntableRewardsOutDto getDepositWheelShake(Long agentId) {
        DepositTurntableRewardsOutDto depositTurntableRewardsOutDto = new DepositTurntableRewardsOutDto();
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        //获取活动
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_WHEEL, agentId, 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
            });
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            List<ProbabilityRandomOutDto> probabilityOfWinningList = new ArrayList<>();
            //中奖区间
            BigDecimal probabilityOfWinning = BigDecimal.ZERO;
            //奖励类型
            Integer rewardType = 1;
            for (Object object : jsonArrays) {
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                //中奖金额
                BigDecimal rewardMoney = new BigDecimal(map.get("rewardMoney"));
                //中奖概率
                BigDecimal probabilityOfWinnings = probabilityOfWinning.add(new BigDecimal(map.get("probabilityOfWinning")));
                if (probabilityOfWinnings.compareTo(probabilityOfWinning) > 0) {
                    probabilityOfWinning = probabilityOfWinnings;
                    ProbabilityRandomOutDto prize = new ProbabilityRandomOutDto(rewardMoney, probabilityOfWinning, rewardType);
                    probabilityOfWinningList.add(prize);
                }
                rewardType++;
            }
            ProbabilityRandomOutDto prize = RandomUtil.lottery(probabilityOfWinningList);
            depositTurntableRewardsOutDto.setRequiredAmount(prize.getRewardAmount());
            depositTurntableRewardsOutDto.setRewardType(prize.getRewardType());
        }
        return depositTurntableRewardsOutDto;
    }

    private void depositWheelJson(DepositWheelOutDto dto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long playerId) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
            });
            dto.setChargeAmount(new BigDecimal(maps.get("chargeAmount")));
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            Integer rewardType = 1;
            for (Object object : jsonArrays) {
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                LotteryInformationOutDto lotteryInformationOutDto = new LotteryInformationOutDto();
                //奖励金额
                lotteryInformationOutDto.setRewardAmount(new BigDecimal(map.get("rewardMoney")));
                //奖励类型
                lotteryInformationOutDto.setRewardType(rewardType);
                dto.getLotteryInformationOutDtoList().add(lotteryInformationOutDto);
                rewardType++;
            }
            if (playerId != null) {
                //获取当前玩家摇奖次数
            }
        }
    }

}
