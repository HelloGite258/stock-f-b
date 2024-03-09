package com.game.business.freeSpins;

import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.game.business.freeSpins.dto.FreeLotteryInformationOutDto;
import com.game.business.freeSpins.dto.FreeSpinsOutDto;
import com.game.business.freeSpins.dto.FreeTurntableRewardsOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.config.ThreadLocalUserData;
import com.game.probabilityRandom.ProbabilityRandomOutDto;
import com.game.utils.RandomUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class FreeSpinsServiceImpl implements FreeSpinsService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Override
    public FreeSpinsOutDto freeSpinsQuery(Long agentId) {
        FreeSpinsOutDto dto = new FreeSpinsOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FREE_SPINS, ThreadLocalUserData.getAgent().getId(), 0);
        try {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            freeSpinsJson(dto, brazilGameCarouseInfo, playerId);
        } catch (Exception e) {
            freeSpinsJson(dto, brazilGameCarouseInfo, null);
        }
        return dto;
    }

    @Override
    public FreeTurntableRewardsOutDto getFreeSpinsShake(Long agentId) {
        FreeTurntableRewardsOutDto freeTurntableRewardsOutDto = new FreeTurntableRewardsOutDto();
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        //获取活动
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FREE_SPINS, agentId, 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Map<String, String> maps = getJSONArray(brazilGameCarouseInfo);
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            List<ProbabilityRandomOutDto> probabilityOfWinningList = new ArrayList<>();
            //中奖区间
            BigDecimal probabilityOfWinning = BigDecimal.ZERO;
            //奖励类型
            Integer rewardType = 1;
            for (Object object : jsonArrays) {
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                //中奖概率
                BigDecimal probabilityOfWinnings = probabilityOfWinning.add(new BigDecimal(map.get("probabilityOfWinning")));
                //中奖金额
                BigDecimal rewardMoney = getIntegerValue(new BigDecimal(map.get("minRewardMoney")), new BigDecimal(map.get("maxRewardMoney")));
                //过滤概率为零的选项
                if (probabilityOfWinnings.compareTo(probabilityOfWinning) > 0) {
                    probabilityOfWinning = probabilityOfWinnings;
                    ProbabilityRandomOutDto prize = new ProbabilityRandomOutDto(rewardMoney, probabilityOfWinning, rewardType);
                    probabilityOfWinningList.add(prize);
                }
                rewardType++;
            }
            ProbabilityRandomOutDto prize = RandomUtil.lottery(probabilityOfWinningList);
            freeTurntableRewardsOutDto.setRequiredAmount(prize.getRewardAmount());
            freeTurntableRewardsOutDto.setRewardType(prize.getRewardType());
        }
        return freeTurntableRewardsOutDto;
    }

    private void freeSpinsJson(FreeSpinsOutDto dto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long playerId) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
            });
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            Integer rewardType = 1;
            for (Object object : jsonArrays) {
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                FreeLotteryInformationOutDto freeLotteryInformationOutDto = new FreeLotteryInformationOutDto();
                BigDecimal minRewardMoney = new BigDecimal(map.get("minRewardMoney"));
                BigDecimal maxRewardMoney = new BigDecimal(map.get("maxRewardMoney"));
                if (minRewardMoney.compareTo(maxRewardMoney) == 0) {
                    //奖励金额
                    freeLotteryInformationOutDto.setRewardAmount(minRewardMoney);
                }
                //奖励类型
                freeLotteryInformationOutDto.setRewardType(rewardType);
                dto.getFreeLotteryInformationOutDtoList().add(freeLotteryInformationOutDto);
                rewardType++;
            }
            if (playerId != null) {
                //获取当前玩家摇奖次数
            }
        }
    }

    private Map<String, String> getJSONArray(BrazilGameCarouseInfo brazilGameCarouseInfo) {
        Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
        });
        return maps;
    }


    /**
     * 获取奖励金额
     * @param minRewardMoney 最小金额
     * @param maxRewardMoney 最大金额
     * @return 奖励金额
     */
    private BigDecimal getIntegerValue(BigDecimal minRewardMoney, BigDecimal maxRewardMoney) {
        BigDecimal implementNum = BigDecimal.ONE;
        BigDecimal rewardMoney;
        if (minRewardMoney.compareTo(maxRewardMoney) == 0) {
            rewardMoney = minRewardMoney;
        } else {
            while (!isIntegerValue(minRewardMoney) && !isIntegerValue(maxRewardMoney)) {
                minRewardMoney = minRewardMoney.multiply(BigDecimal.TEN);
                maxRewardMoney = maxRewardMoney.multiply(BigDecimal.TEN);
                implementNum = implementNum.multiply(BigDecimal.TEN);
            }
            rewardMoney = new BigDecimal(ThreadLocalRandom.current().nextInt(minRewardMoney.intValue(), maxRewardMoney.add(BigDecimal.ONE).intValue())).divide(implementNum);
        }
        return rewardMoney;
    }

    /**
     * 金额整数判断
     * @param bigDecimal 金额
     * @return 是否
     */
    private boolean isIntegerValue(BigDecimal bigDecimal) {
        return bigDecimal.scale() <= 0 || bigDecimal.stripTrailingZeros().scale() <= 0;
    }
}
