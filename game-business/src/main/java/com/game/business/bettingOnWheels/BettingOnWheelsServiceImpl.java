package com.game.business.bettingOnWheels;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.bettingOnWheels.dto.out.BetOutDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsOutDto;
import com.game.business.bettingOnWheels.dto.out.BettingOnWheelsWinningOutDto;
import com.game.business.bettingOnWheels.dto.out.LotteryOutDto;
import com.game.business.bettingOnWheels.mapper.BettingOnWheelsMapper;
import com.game.business.freeSpins.dto.FreeRecordOutDto;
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
import com.game.utils.TimeQueryUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class BettingOnWheelsServiceImpl implements BettingOnWheelsService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BettingOnWheelsMapper bettingOnWheelsMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    public BettingOnWheelsOutDto bettingOnWheelsQuery(Long agentId) {
        BettingOnWheelsOutDto bettingOnWheelsOutDto = new BettingOnWheelsOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_BETTING_ON_WHEELS, agentId, 0);
        try {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            bettingOnWheelsJson(bettingOnWheelsOutDto, brazilGameCarouseInfo, agentId, playerId);
        } catch (Exception e) {
            bettingOnWheelsJson(bettingOnWheelsOutDto, brazilGameCarouseInfo, agentId, null);
        }
        return bettingOnWheelsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BettingOnWheelsWinningOutDto bettingOnWheelsLottery(Long agentId) {
        BettingOnWheelsWinningOutDto bettingOnWheelsWinningOutDto = new BettingOnWheelsWinningOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_BETTING_ON_WHEELS, agentId, 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            String receiveDate = TimeQueryUtil.timeQuery(1).getStartTime();
            //获取可摇奖次数
            Integer drawsNumber = bettingOnWheelsMapper.getBettingRecordsLog(agentId, playerId, receiveDate);
            if (drawsNumber == null || drawsNumber < 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1098);
            }
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });
            List<ProbabilityRandomOutDto> probabilityOfWinningList = new ArrayList<>();
            for (Map<String, String> map : mapList) {
                //奖励类型
                Integer rewardType = -1;
                List<Map<String, String>> paramMapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(map.get("paramList"))), new TypeReference<List<Map<String, String>>>() {
                });

                //中奖区间
                BigDecimal probabilityOfWinning = BigDecimal.ZERO;
                for (Map<String, String> paramMap : paramMapList) {
                    //打码倍数
                    BigDecimal betAmountLimit = new BigDecimal(paramMap.get("betAmountLimit"));
                    //中奖概率
                    BigDecimal probabilityOfWinningFilter = probabilityOfWinning.add(new BigDecimal(paramMap.get("probabilityOfWinning")));
                    //中奖金额
                    BigDecimal rewardMoney = new BigDecimal(paramMap.get("rewardMoney"));
                    //过滤概率为零的选项
                    if (probabilityOfWinningFilter.compareTo(probabilityOfWinning) > 0) {
                        probabilityOfWinning = probabilityOfWinningFilter;
                        ProbabilityRandomOutDto prize = new ProbabilityRandomOutDto(rewardMoney, probabilityOfWinning, rewardType, betAmountLimit);
                        probabilityOfWinningList.add(prize);
                    }
                    rewardType++;
                }
            }
            //摇奖
            ProbabilityRandomOutDto prize = RandomUtil.lottery(probabilityOfWinningList);
            bettingOnWheelsWinningOutDto.setRewardType(prize.getRewardType());
            bettingOnWheelsWinningOutDto.setRewardAmount(prize.getRewardAmount());
            drawsNumber = drawsNumber - 1;
            if (drawsNumber > 0) {
                bettingOnWheelsWinningOutDto.setDrawsNumber(drawsNumber);
            }
            bettingOnWheelsMapper.updateBettingRecordsLog(agentId, playerId, receiveDate);
            //设置订单id
            String txId = MD5Util.MD5Encode(playerId + ":" + new Date().getTime(), "utf8");
            OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
            opPlayerBalanceInDto.setTransactionId(txId);
            opPlayerBalanceInDto.setPlayerId(playerId);
            opPlayerBalanceInDto.setAgentId(agentId);
            opPlayerBalanceInDto.setOpAmount(prize.getRewardAmount());
            opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
            opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
            opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_BETTING_ON_WHEELS);
            opPlayerBalanceInDto.setOperator("Betting On Wheels");
            opPlayerBalanceInDto.setOperateSource("Betting On Wheels Reward Amount" + prize.getRewardAmount());
            //金币 福利日志 修改余额
            playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
            if (prize.getBetAmountLimit().compareTo(BigDecimal.ZERO) > 0) {
                //增加打码
                verificationOfWithdrawalLogService.upVerificationOfWithdrawal(agentId, playerId, prize.getRewardAmount(), BigDecimal.ZERO, prize.getBetAmountLimit(), WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_FREE_SPINS, false);
            }
            LocalDateTime lotteryTime = LocalDateTime.now();
            //添加摇奖记录
            bettingOnWheelsMapper.setPlayerDrawsNumber(agentId, playerId, ThreadLocalUserData.getUser().getCustId(), prize.getRewardAmount(), prize.getRewardAmount().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0, lotteryTime);
        }
        return bettingOnWheelsWinningOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bettingOnWheelsRewardCollection(Long agentId) {
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_BETTING_ON_WHEELS, agentId, 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });
            String receiveDate = TimeQueryUtil.timeQuery(1).getStartTime();
            //当前投注局数
            Integer bettingNumber = bettingOnWheelsMapper.dayBettingRecordsLog(agentId, playerId, receiveDate);
            if (bettingNumber > 0) {
                //获取领奖类型
                Integer drawsNumber = bettingOnWheelsMapper.getBettingRewardType(agentId, playerId, receiveDate);
                if (ObjectUtils.isEmpty(drawsNumber)) {
                    drawsNumber = 0;
                }
                for (Map<String, String> map : mapList) {
                    List<Map<String, String>> betMapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(map.get("betList"))), new TypeReference<List<Map<String, String>>>() {
                    });
                    if (drawsNumber >= betMapList.size()) {
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
                    }
                    Integer rewardType = 1;
                    for (Map<String, String> map1 : betMapList) {
                        if (ObjectUtils.isEmpty(drawsNumber) || drawsNumber < rewardType) {
                            if (bettingNumber >= Integer.valueOf(map1.get("betNums"))) {
                                bettingOnWheelsMapper.setBettingRecordsLog(agentId, playerId, Integer.valueOf(map1.get("rewardsNumber")), rewardType, receiveDate);
                            }
                        }
                        rewardType++;
                    }
                }
            } else {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
            }
        }
    }

    @Override
    public IPage<FreeRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return bettingOnWheelsMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public IPage<FreeRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return bettingOnWheelsMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, null);
    }

    private void bettingOnWheelsJson(BettingOnWheelsOutDto bettingOnWheelsOutDto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long agentId, Long playerId) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });
            for (Map<String, String> map : mapList) {
                //投注集合
                List<Map<String, String>> betMapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(map.get("betList"))), new TypeReference<List<Map<String, String>>>() {
                });
                Integer activityType = 1;
                for (Map<String, String> betMap : betMapList) {
                    BetOutDto betOutDto = new BetOutDto();
                    betOutDto.setBetNums(Long.valueOf(betMap.get("betNums")));
                    betOutDto.setRewardsNumber(Long.valueOf(betMap.get("rewardsNumber")));
                    betOutDto.setActivityType(activityType);
                    bettingOnWheelsOutDto.getBetOutDtoList().add(betOutDto);
                    activityType++;
                }
                //摇奖集合
                List<Map<String, String>> lotteryMapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(map.get("paramList"))), new TypeReference<List<Map<String, String>>>() {
                });
                Integer rewardType = -1;
                for (Map<String, String> lotteryMap : lotteryMapList) {
                    LotteryOutDto lotteryOutDto = new LotteryOutDto();
                    lotteryOutDto.setRewardMoney(new BigDecimal(lotteryMap.get("rewardMoney")));
                    lotteryOutDto.setRewardType(rewardType);
                    bettingOnWheelsOutDto.getLotteryOutDtoList().add(lotteryOutDto);
                    rewardType++;
                }
            }
            if (playerId != null) {
                //当前投注局数
                Integer bettingNumber = bettingOnWheelsMapper.dayBettingRecordsLog(agentId, playerId, TimeQueryUtil.timeQuery(1).getStartTime());
                if (bettingNumber != null) {
                    bettingOnWheelsOutDto.setCurrentNumber(bettingNumber);
                }
                //获取可摇奖次数
                Integer drawsNumber = bettingOnWheelsMapper.getBettingRecordsLog(agentId, playerId, TimeQueryUtil.timeQuery(1).getStartTime());
                if (drawsNumber != null) {
                    bettingOnWheelsOutDto.setDrawsNumber(drawsNumber);
                }
            }
        }
    }
}
