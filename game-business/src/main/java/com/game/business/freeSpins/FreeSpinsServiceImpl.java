package com.game.business.freeSpins;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.freeSpins.dto.FreeLotteryInformationOutDto;
import com.game.business.freeSpins.dto.FreeRecordOutDto;
import com.game.business.freeSpins.dto.FreeSpinsOutDto;
import com.game.business.freeSpins.dto.FreeTurntableRewardsOutDto;
import com.game.business.freeSpins.mapper.FreeSpinsMapper;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.probabilityRandom.ProbabilityRandomOutDto;
import com.game.utils.MD5Util;
import com.game.utils.RandomUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class FreeSpinsServiceImpl implements FreeSpinsService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private FreeSpinsMapper freeSpinsMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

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
    @Transactional
    public FreeTurntableRewardsOutDto getFreeSpinsShake(Long agentId) {
        FreeTurntableRewardsOutDto freeTurntableRewardsOutDto = new FreeTurntableRewardsOutDto();
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        //获取活动
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FREE_SPINS, agentId, 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            //获取当前玩家下次摇奖时间
            LocalDateTime nextLotteryTime = freeSpinsMapper.getPlayerDrawsNumber(playerId);
            if (nextLotteryTime != null) {
                if (LocalDateTime.now().isBefore(nextLotteryTime)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1098);
                }
            }
            Map<String, String> maps = getJSONArray(brazilGameCarouseInfo);
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            //下次摇奖时间间隔(小时)
            Long cycleTime = Long.valueOf(maps.get("cycleTime"));
            List<ProbabilityRandomOutDto> probabilityOfWinningList = new ArrayList<>();
            //中奖区间
            BigDecimal probabilityOfWinning = BigDecimal.ZERO;
            //奖励类型
            Integer rewardType = -1;
            for (Object object : jsonArrays) {
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                //打码倍数
                BigDecimal betAmountLimit = new BigDecimal(map.get("betAmountLimit"));
                //中奖概率
                BigDecimal probabilityOfWinnings = probabilityOfWinning.add(new BigDecimal(map.get("probabilityOfWinning")));
                //中奖金额
                BigDecimal rewardMoney = getIntegerValue(new BigDecimal(map.get("minRewardMoney")), new BigDecimal(map.get("maxRewardMoney")));
                //过滤概率为零的选项
                if (probabilityOfWinnings.compareTo(probabilityOfWinning) > 0) {
                    probabilityOfWinning = probabilityOfWinnings;
                    ProbabilityRandomOutDto prize = new ProbabilityRandomOutDto(rewardMoney, probabilityOfWinning, rewardType, betAmountLimit);
                    probabilityOfWinningList.add(prize);
                }
                rewardType++;
            }
            ProbabilityRandomOutDto prize = RandomUtil.lottery(probabilityOfWinningList);
            LocalDateTime lotteryTime = LocalDateTime.now();
            LocalDateTime lotteryTimes = lotteryTime.plusHours(cycleTime);

            if (prize.getRewardAmount().compareTo(BigDecimal.ZERO) > 0) {
                //设置订单id
                String txId = MD5Util.MD5Encode(playerId + ":" + new Date().getTime(), "utf8");
                OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                opPlayerBalanceInDto.setTransactionId(txId);
                opPlayerBalanceInDto.setPlayerId(playerId);
                opPlayerBalanceInDto.setAgentId(agentId);
                opPlayerBalanceInDto.setOpAmount(prize.getRewardAmount());
                opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
                opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
                opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_FREE_SPINS);
                opPlayerBalanceInDto.setOperator("Free Spins");
                opPlayerBalanceInDto.setOperateSource("Free Spins Reward Amount" + prize.getRewardAmount());
                //金币 福利日志 修改余额
                playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                if (prize.getBetAmountLimit().compareTo(BigDecimal.ZERO) > 0) {
                    //增加打码
                    verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                            agentId,
                            playerId,
                            prize.getRewardAmount(),
                            BigDecimal.ZERO,
                            prize.getBetAmountLimit(),
                            WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FREE_SPINS,
                            false);
                }
            }
            //添加摇奖记录
            freeSpinsMapper.setPlayerDrawsNumber(agentId, playerId,
                    ThreadLocalUserData.getUser().getCustId(),
                    prize.getRewardAmount(),
                    prize.getRewardAmount().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0,
                    lotteryTimes,
                    lotteryTime);
            freeTurntableRewardsOutDto.setRequiredAmount(prize.getRewardAmount());
            freeTurntableRewardsOutDto.setRewardType(prize.getRewardType());
            freeTurntableRewardsOutDto.setNextLotteryTime(ChronoUnit.SECONDS.between(lotteryTime, lotteryTimes));
        }
        return freeTurntableRewardsOutDto;
    }

    @Override
    public IPage<FreeRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return freeSpinsMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public IPage<FreeRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return freeSpinsMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, null);
    }

    private void freeSpinsJson(FreeSpinsOutDto dto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long playerId) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
            });
            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            Integer rewardType = -1;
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
                //获取当前玩家下次摇奖时间
                LocalDateTime lotteryTime = freeSpinsMapper.getPlayerDrawsNumber(playerId);
                if (lotteryTime != null) {
                    Long nextLotteryTime = ChronoUnit.SECONDS.between(LocalDateTime.now(), lotteryTime);
                    if (nextLotteryTime <= 0) {
                        dto.setOrderNumber(1);
                        dto.setNextLotteryTime(0L);
                    } else {
                        dto.setNextLotteryTime(nextLotteryTime);
                    }
                } else {
                    dto.setOrderNumber(1);
                    dto.setNextLotteryTime(0L);
                }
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
     *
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
     *
     * @param bigDecimal 金额
     * @return 是否
     */
    private boolean isIntegerValue(BigDecimal bigDecimal) {
        return bigDecimal.scale() <= 0 || bigDecimal.stripTrailingZeros().scale() <= 0;
    }
}
