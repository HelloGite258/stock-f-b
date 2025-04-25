package com.game.business.depositWheel;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.depositWheel.dto.in.DepositWheelInDto;
import com.game.business.depositWheel.dto.out.DepositRecordOutDto;
import com.game.business.depositWheel.dto.out.DepositWheelOutDto;
import com.game.business.depositWheel.dto.out.LotteryInformationOutDto;
import com.game.business.depositWheel.dto.out.DepositTurntableRewardsOutDto;
import com.game.business.depositWheel.mapper.DepositWheelMapper;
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
import java.util.*;


@Service
public class DepositWheelServiceImpl implements DepositWheelService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private DepositWheelMapper depositWheelMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    public List<DepositWheelOutDto> depositWheelQuery(Long agentId) {
        List<DepositWheelOutDto> dto = new ArrayList<>();
//        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_WHEEL, ThreadLocalUserData.getAgent().getId(), 0);
//        try {
//            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
//            depositWheelJson(dto, brazilGameCarouseInfo, playerId, agentId);
//        } catch (Exception e) {
//            depositWheelJson(dto, brazilGameCarouseInfo, null, agentId);
//        }
        return dto;
    }

    @Override
    @Transactional
    public DepositTurntableRewardsOutDto getDepositWheelShake(Long agentId, DepositWheelInDto dto) {
        DepositTurntableRewardsOutDto depositTurntableRewardsOutDto = new DepositTurntableRewardsOutDto();
//        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
//        //获取活动
//        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_WHEEL, agentId, 1);
//        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
//            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
//            });
//            Map<String, String> maps = mapList.get(dto.getActivityType() - 1);
//            if (maps == null) {
//                throw new ServiceBaseException(ServiceErrorCode.ERROR1097);
//            }
//            //获取玩家摇奖次数
//            Integer orderNumber = depositWheelMapper.getPlayerOrderNumber(agentId, playerId, dto.getActivityType());
//            if (orderNumber == null || orderNumber <= 0) {
//                throw new ServiceBaseException(ServiceErrorCode.ERROR1098);
//            }
//            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
//            List<ProbabilityRandomOutDto> probabilityOfWinningList = new ArrayList<>();
//            //中奖区间
//            BigDecimal probabilityOfWinning = BigDecimal.ZERO;
//            //奖励类型
//            Integer rewardType = -1;
//            for (Object object : jsonArrays) {
//                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
//                });
//                //打码倍数
//                BigDecimal betAmountLimit = new BigDecimal(map.get("betAmountLimit"));
//                //中奖金额
//                BigDecimal rewardMoney = new BigDecimal(map.get("rewardMoney"));
//                //中奖概率
//                BigDecimal probabilityOfWinnings = probabilityOfWinning.add(new BigDecimal(map.get("probabilityOfWinning")));
//                if (probabilityOfWinnings.compareTo(probabilityOfWinning) > 0) {
//                    probabilityOfWinning = probabilityOfWinnings;
//                    ProbabilityRandomOutDto prize = new ProbabilityRandomOutDto(rewardMoney, probabilityOfWinning, rewardType, betAmountLimit);
//                    probabilityOfWinningList.add(prize);
//                }
//                rewardType++;
//            }
//            ProbabilityRandomOutDto prize = RandomUtil.lottery(probabilityOfWinningList);
//            depositTurntableRewardsOutDto.setRequiredAmount(prize.getRewardAmount());
//            depositTurntableRewardsOutDto.setRewardType(prize.getRewardType());
//            depositTurntableRewardsOutDto.setOrderNumber(orderNumber - 1);
//            //修改玩家摇奖次数
//            depositWheelMapper.setPlayerOrderNumber(agentId, playerId, dto.getActivityType());
//            //设置订单id
//            String txId = MD5Util.MD5Encode(playerId + ":" + new Date().getTime(), "utf8");
//            OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
//            opPlayerBalanceInDto.setTransactionId(txId);
//            opPlayerBalanceInDto.setPlayerId(playerId);
//            opPlayerBalanceInDto.setAgentId(agentId);
//            opPlayerBalanceInDto.setOpAmount(prize.getRewardAmount());
//            opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
//            opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
//            opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_DEPOSIT_WHEEL);
//            opPlayerBalanceInDto.setOperator("Deposit Wheel");
//            opPlayerBalanceInDto.setOperateSource("Deposit Wheel Reward Amount" + prize.getRewardAmount());
//            //金币 福利日志 修改余额
//            playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
//            if (prize.getBetAmountLimit().compareTo(BigDecimal.ZERO) > 0) {
//                //增加打码
//                verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
//                        agentId,
//                        playerId,
//                        prize.getRewardAmount(),
//                        BigDecimal.ZERO,
//                        prize.getBetAmountLimit(),
//                        WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_DEPOSIT_WHEEL,
//                        false);
//            }
//            //添加摇奖记录
//            depositWheelMapper.setPlayerDrawsNumber(agentId, playerId,
//                    ThreadLocalUserData.getUser().getCustId(),
//                    prize.getRewardAmount(),
//                    prize.getRewardAmount().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
//        }
        return depositTurntableRewardsOutDto;
    }

    @Override
    public IPage<DepositRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return depositWheelMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, ThreadLocalUserData.getUser().getPlayerId());
    }

    @Override
    public IPage<DepositRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize) {
        return depositWheelMapper.getLotteryRecord(new Page<>(pageNo, pageSize), agentId, null);
    }

    private void depositWheelJson(List<DepositWheelOutDto> dto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long playerId, Long agentId) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });
            Integer activityType = 1;
            for (Map<String, String> maps : mapList) {
                DepositWheelOutDto depositWheelOutDto = new DepositWheelOutDto();
                depositWheelOutDto.setChargeAmount(new BigDecimal(maps.get("chargeAmount")));
                depositWheelOutDto.setActivityType(activityType);
                JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
                Integer rewardType = -1;
                for (Object object : jsonArrays) {
                    Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                    });
                    LotteryInformationOutDto lotteryInformationOutDto = new LotteryInformationOutDto();
                    //奖励金额
                    lotteryInformationOutDto.setRewardAmount(new BigDecimal(map.get("rewardMoney")));
                    //奖励类型
                    lotteryInformationOutDto.setRewardType(rewardType);
                    depositWheelOutDto.getLotteryInformationOutDtoList().add(lotteryInformationOutDto);
                    rewardType++;
                }
                if (playerId != null) {
                    //获取当前玩家摇奖次数
                    Integer orderNumber = depositWheelMapper.getPlayerOrderNumber(agentId, playerId, activityType);
                    if (orderNumber != null) {
                        depositWheelOutDto.setOrderNumber(orderNumber);
                    }
                }
                dto.add(depositWheelOutDto);
                activityType++;
            }
        }
    }

}
