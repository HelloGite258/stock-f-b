package com.game.business.turntableRewards;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.turntableRewards.dto.*;
import com.game.business.turntableRewards.entity.TurntableRewards;
import com.game.business.turntableRewards.mapper.TurntableRewardsMapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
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

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    public RewardAmountOutDto getTurntableActivityRewardAmount(Long agentId) {
        RewardAmountOutDto turntableActivityOutDtoList = new RewardAmountOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_TURNTABLE_REWARDS, ThreadLocalUserData.getAgent().getId(), 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            turntableActivityOutDtoList.setDescription(brazilGameCarouseInfo.getDescription());
            turntableActivityOutDtoList.setTurntableRewardsOutDto(this.getShakeNumber(agentId));
            Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
            });
            Integer rewardType = 1;
            RewardAmountListOutDto rewardAmountOutDto = new RewardAmountListOutDto();
            rewardAmountOutDto.setRewardType(-1);
            turntableActivityOutDtoList.getRewardAmountListOutDto().add(rewardAmountOutDto);

            rewardAmountOutDto = new RewardAmountListOutDto();
            rewardAmountOutDto.setRewardType(-2);
            turntableActivityOutDtoList.getRewardAmountListOutDto().add(rewardAmountOutDto);

            JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
            for (Object object : jsonArrays) {
                rewardAmountOutDto = new RewardAmountListOutDto();
                rewardAmountOutDto.setRewardType(rewardType + 4);
                turntableActivityOutDtoList.getRewardAmountListOutDto().add(rewardAmountOutDto);
                Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
                });
                rewardAmountOutDto = new RewardAmountListOutDto();
                rewardAmountOutDto.setRewardAmount(new BigDecimal(map.get("rewardMoney").toString()));
                rewardAmountOutDto.setRewardType(rewardType);
                turntableActivityOutDtoList.getRewardAmountListOutDto().add(rewardAmountOutDto);
                rewardType++;
            }
        }
        return turntableActivityOutDtoList;
    }

    @Override
    public TurntableRewardsOutDto getShakeNumber(Long agentId) {
        TurntableRewardsOutDto turntableRewardsOutDto;
        try {
            turntableRewardsOutDto = turntableRewardsMapper.getShakeNumber(ThreadLocalUserData.getUser().getPlayerId(), agentId);
            if (turntableRewardsOutDto == null) {
                turntableRewardsOutDto = new TurntableRewardsOutDto();
                turntableRewardsOutDto.setOrderNumber(1);
            }
        } catch (Exception e) {
            turntableRewardsOutDto = new TurntableRewardsOutDto();
        }
        return turntableRewardsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TurntableRewardsOutDto getShake() {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        String playerAccount = ThreadLocalUserData.getUser().getCustId();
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
            turntableRewardsMapper.getTurntableRewardsUpdate(turntableRewards.getId(), winningAmount, complianceStatus, turntableRewards.getWithdrawalTimeLimit());
            //当前奖励金额
            turntableRewardsOutDto.setWinningAmount(winningAmount);
            //中奖金额
            turntableRewardsOutDto.setRequiredAmount(requiredAmount);
            //摇奖次数
            turntableRewardsOutDto.setOrderNumber(turntableRewards.getOrderNumber() - 1);
            //提现目标金额
            turntableRewardsOutDto.setRewardAmount(turntableRewards.getRewardAmount());
            //随机福袋类型
            Integer randomNum = ThreadLocalRandom.current().nextInt(5, 9);
            //奖励类型
            turntableRewardsOutDto.setRewardType(randomNum);
            //摇奖记录添加
            turntableRewardsMapper.getLotteryRecordAdd(playerId, agentId, requiredAmount, turntableRewards.getId(), 1, playerAccount);
        } else {
            turntableRewards = new TurntableRewards();
            BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_TURNTABLE_REWARDS, agentId, 1);
            if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
                List<Integer> aList = new ArrayList<>();
                Integer a = 0;
                Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
                });
                JSONArray jsonArray = JSONArray.parseArray(maps.get("paramList"));
                while (a < jsonArray.size()) {
                    Map<String, Object> map = JSON.parseObject(JSON.toJSONString(jsonArray.get(a)), new TypeReference<Map<String, Object>>() {
                    });
                    if (map.get("availFlag") != null && Boolean.parseBoolean(map.get("availFlag").toString())) {
                        for (int i = jsonArray.size() - a; i > 0; i--) {
                            aList.add(a);
                        }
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
                //打码倍数
                BigDecimal betAmountLimit = new BigDecimal(map.get("betAmountLimit").toString());
                //目标金额
                BigDecimal rewardMoney = new BigDecimal(map.get("rewardMoney").toString());
                //邀请时效
                Integer invitationTimeLimit = Integer.parseInt(maps.get("invitationTimeLimit"));
                //提现时效
                Integer withdrawalTimeLimit = Integer.parseInt(maps.get("withdrawalTimeLimit"));
                //奖励数据记录添加
                SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
                Date date = new Date();
                String lotteryDate = sdf.format(date);
                turntableRewards.setPlayerAccount(ThreadLocalUserData.getUser().getCustId().toLowerCase());
                turntableRewards.setAgentAccount(ThreadLocalUserData.getAgent().getAgentId());
                turntableRewards.setPlayerId(playerId);
                turntableRewards.setLotteryDate(lotteryDate);
                turntableRewards.setAgentId(agentId);
                turntableRewards.setWinningAmount(winningAmount);
                turntableRewards.setInvitationTimeLimit(invitationTimeLimit);
                turntableRewards.setWithdrawalTimeLimit(withdrawalTimeLimit);
                turntableRewards.setOrderNumber(freeFrequency);
                turntableRewards.setRewardMoney(rewardMoney);
                turntableRewards.setMumNumber(mumNumber);
                turntableRewards.setBetAmountLimit(betAmountLimit);
                turntableRewardsMapper.getShake(turntableRewards);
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
                //摇奖记录添加
                turntableRewardsMapper.getLotteryRecordAdd(playerId, agentId, winningAmount, turntableRewards.getId(), 1, playerAccount);
            }
        }
        return turntableRewardsOutDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getWithdrawal() {
        Long playerId = ThreadLocalUserData.getUser().getPlayerId();
        String playerAccount = ThreadLocalUserData.getUser().getCustId();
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
        turntableRewardsMapper.getLotteryRecordAdd(playerId, agentId, turntableRewards.getRewardAmount(), turntableRewards.getId(), 2, playerAccount);
        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setTransactionId(turntableRewards.getId().toString());
        opPlayerBalanceInDto.setPlayerId(playerId);
        opPlayerBalanceInDto.setAgentId(agentId);
        opPlayerBalanceInDto.setOpAmount(turntableRewards.getRewardAmount());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_TURNTABLE_REWARDS);
        opPlayerBalanceInDto.setOperator("Lottery Activities");
        opPlayerBalanceInDto.setOperateSource("Collection Time " + df.format(new Date()) + " " + turntableRewards.getId());
        //金币 福利日志 修改余额
        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        if (turntableRewards.getBetAmountLimit().compareTo(BigDecimal.ZERO) > 0) {
            //增加打码
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    agentId,
                    playerId,
                    turntableRewards.getRewardAmount(),
                    BigDecimal.ZERO,
                    turntableRewards.getBetAmountLimit(),
                    BaseConstants.CAROUSE_TYPE_TURNTABLE_REWARDS,
                    false);
        }

    }

    @Override
    public IPage<LotteryRecordOutDto> getLotteryRecord(Long agentId, Integer pageNo, Integer pageSize) {
        IPage<LotteryRecordOutDto> page;
        try {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            page = turntableRewardsMapper.getLotteryRecord(new Page<>(pageNo, pageSize), playerId, agentId);
        } catch (Exception e) {
            page = new Page<>();
        }
        return page;
    }

    @Override
    public IPage<WinningRecordOutDto> getWinningRecord(Long agentId, Integer pageNo, Integer pageSize) {
        Long total = 10L;
        IPage<WinningRecordOutDto> page = turntableRewardsMapper.getWinningRecord(new Page<>(pageNo, pageSize), agentId, total);
//        Random random = new Random();
//        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CAROUSE_TYPE_TURNTABLE_REWARDS, ThreadLocalUserData.getAgent().getId(), 0);
//        Map<String, String> maps = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams()).get(0)), new TypeReference<Map<String, String>>() {
//        });
//        List<BigDecimal> rewardMoneyList = new ArrayList<>();
//        JSONArray jsonArrays = JSONArray.parseArray(maps.get("paramList"));
//        for (Object object : jsonArrays) {
//            Map<String, String> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, String>>() {
//            });
//            rewardMoneyList.add(new BigDecimal(map.get("rewardMoney").toString()));
//        }
//        page.getRecords().forEach(item -> {
//            if (item.getWithdrawalAmount().compareTo(new BigDecimal(100)) < 0) {
//                item.setWithdrawalAmount(rewardMoneyList.get(random.nextInt(rewardMoneyList.size())));
//                item.setWithdrawalTime(getRandomDateTime());
//            }
//        });
        return page;
    }

    private LocalDateTime getRandomDateTime() {
        // 获取当前年份、月份和日期
        int year = LocalDate.now().getYear();
        int month = LocalDate.now().getMonthValue();
        int dayOfMonth = LocalDate.now().getDayOfMonth();

        // 设置最小和最大的小时、分钟和秒数
        int minHour = 0;
        int maxHour = 23;
        int maxMinute = 59;

        // 生成随机的小时、分钟和秒数
        Random random = new Random();
        int hour = random.nextInt((maxHour - minHour + 1)) + minHour;
        int minute = random.nextInt((maxMinute - minHour + 1)) + minHour;
        int second = random.nextInt((maxMinute - minHour + 1)) + minHour;

        // 构造随机的LocalDateTime对象
        LocalDateTime randomDateTime = LocalDateTime.of(year, month, dayOfMonth, hour, minute, second);
        return randomDateTime;
    }
}
