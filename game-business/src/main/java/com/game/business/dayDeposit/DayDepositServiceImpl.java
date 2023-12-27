package com.game.business.dayDeposit;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.dto.out.DayDepositQueryOutDto;
import com.game.business.dayDeposit.dto.DayDepositInDto;
import com.game.business.dayDeposit.dto.DayDepositOutDto;
import com.game.business.dayDeposit.dto.ParamConfigDtoListOutDto;
import com.game.business.dayDeposit.dto.RechargeCommissionOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilTranscationLogInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.Constants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 每日充值奖励
 *
 * @author lw
 * date 2023-11-13
 * Version 1.0
 */
@Service
public class DayDepositServiceImpl implements DayDepositService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Override
    public DayDepositQueryOutDto dayDepositQuery(Long agentId) {
        DayDepositQueryOutDto dto=new DayDepositQueryOutDto();
        List<DayDepositOutDto> bindRewardsOutDtoList = new ArrayList<>();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_DAYDEPOSIT, agentId);
        if(brazilGameCarouseInfo==null){
            dto.setAvailable(false);
            dto.setList(bindRewardsOutDtoList);
            return dto;
        }
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(1);
        try {
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            dayDepositOutJson(brazilGameCarouseInfo, player, timeQuery, bindRewardsOutDtoList);
        } catch (Exception e) {
            dayDepositOutJson(brazilGameCarouseInfo, null, timeQuery, bindRewardsOutDtoList);
        }
        dto.setAvailable(true);
        dto.setList(bindRewardsOutDtoList);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dayDepositCollection(DayDepositInDto dayDepositInDto) {
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_DAYDEPOSIT, dayDepositInDto.getAgentId(), 1);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            // 获取玩家信息
            BrazilPlayerInfo player = ThreadLocalUserData.getUser().getPlayerInfo();
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                BigDecimal depositAmountLimit = new BigDecimal(map.get("depositAmountLimit").toString()).setScale(3, BigDecimal.ROUND_HALF_UP);
                if (dayDepositInDto.getDepositAmountLimit().compareTo(depositAmountLimit) == 0) {
                    TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(1);
                    List<String> list = null;
                    //判断是否已经领取
                    List<BrazilWelfareDeliveryLogsEntity> brazilWelfareDeliveryLogsEntity = getWelfareDeliveryLogs(player.getId(), player.getAgentId(), brazilGameCarouseInfo.getActivityType(), timeQuery.getStartTime());
                    if (brazilWelfareDeliveryLogsEntity != null) {
                        list = brazilWelfareDeliveryLogsEntity.stream().map(BrazilWelfareDeliveryLogsEntity::getTxid).collect(Collectors.toList());
                        Map<BigDecimal, Integer> receivedNumMap = getReceivedNumMap(player.getId(), player.getAgentId(), list, timeQuery);
                        if (receivedNumMap.containsKey(depositAmountLimit) && receivedNumMap.get(depositAmountLimit) >= Integer.parseInt(map.get("dayNum").toString())) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
                        }
                    }
                    //获取当天的充值订单
                    List<BrazilTranscationLogInfo> transCationLogInfoList = getTransCationLogInfo(player.getId(), player.getAgentId(), depositAmountLimit,
                            list, timeQuery.getStartTime(), timeQuery.getEndTime());
                    if (transCationLogInfoList != null && !transCationLogInfoList.isEmpty()) {
                        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                        BigDecimal rewardAmount = new BigDecimal(map.get("rewardMoney").toString());
                        opPlayerBalanceInDto.setAgentId(player.getAgentId());
                        opPlayerBalanceInDto.setPlayerId(player.getId());
                        opPlayerBalanceInDto.setOpAmount(rewardAmount);
                        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_ADD_DAILY_RECHARGE);
                        opPlayerBalanceInDto.setOperator("Daily Recharge");
                        opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
                        opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
                        opPlayerBalanceInDto.setOperateSource("Daily Recharge " + map.get("depositAmountLimit"));
                        opPlayerBalanceInDto.setTransactionId(transCationLogInfoList.get(0).getTransactionId());
                        opPlayerBalanceInDto.setRewardLevel(player.getStatus());
                        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                        //金币 福利日志 修改余额
                        brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                        //增加打码
                        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(player.getAgentId(), player.getId(), BigDecimal.ZERO, rewardAmount, BigDecimal.ZERO,
                                new BigDecimal(map.get("betAmountLimit").toString()), transCationLogInfoList.get(0).getId(), false);
                    } else {
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1072);
                    }
                }
            }
        }
    }

    @Override
    public RechargeCommissionOutDto rechargeCommissionQuery(Long agentId) {
        RechargeCommissionOutDto rechargeCommissionOutDto = new RechargeCommissionOutDto();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_RECHARGE_REBATE, agentId, 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                rechargeCommissionOutDto.setMaxRewardAmount(new BigDecimal(map.get("maxRewardAmount").toString()));
                List<Map<String, Object>> mapList = JSON.parseObject(JSON.toJSONString(map.get("paramConfigDtoList")), new TypeReference<List<Map<String, Object>>>() {
                });
                List<ParamConfigDtoListOutDto> RechargeCommissionOutDto = new ArrayList<>();
                for (Map<String, Object> map1 : mapList) {
                    ParamConfigDtoListOutDto paramConfigDtoListOutDto = new ParamConfigDtoListOutDto();
                    paramConfigDtoListOutDto.setDepositAmountLimit(new BigDecimal(map1.get("depositAmountLimit").toString()));
                    paramConfigDtoListOutDto.setRewardRate(new BigDecimal(map1.get("rewardRate").toString()).divide(new BigDecimal(100)));
                    RechargeCommissionOutDto.add(paramConfigDtoListOutDto);
                }
                rechargeCommissionOutDto.setRechargeCommissionOutDto(RechargeCommissionOutDto);
            }
        }
        return rechargeCommissionOutDto;
    }

    /**
     * 获取当日充值福利领取详情
     *
     * @param playerId     玩家ID
     * @param agentId      代理ID
     * @param activityType 活动类型
     * @param startTime    当前日期
     * @return BrazilWelfareDeliveryLogsEntity 福利订单号
     */
    private List<BrazilWelfareDeliveryLogsEntity> getWelfareDeliveryLogs(Long playerId, Long agentId, Integer activityType, String startTime) {
        return welfareDeliveryLogsMapper.selectList(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .select(BrazilWelfareDeliveryLogsEntity::getTxid)
                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerId)
                .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, agentId)
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, activityType)
                .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, startTime));
    }

    /**
     * 获取当日充值订单详情
     *
     * @param playerId      玩家ID
     * @param agentId       代理ID
     * @param operateAmount 充值金额
     * @param list          过滤的订单集合
     * @param startTime     当前日期开始时间
     * @param endTime       当前日期结束时间
     * @return 订单号和订单ID实体类集合
     */
    private List<BrazilTranscationLogInfo> getTransCationLogInfo(Long playerId, Long agentId, BigDecimal operateAmount, List<String> list, String startTime, String endTime) {
        return brazilTranscationLogInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                        .select(BrazilTranscationLogInfo::getId, BrazilTranscationLogInfo::getTransactionId)
                        .eq(BrazilTranscationLogInfo::getPlayerId, playerId)
                        .eq(BrazilTranscationLogInfo::getAgentId, agentId)
                        .and(o -> o.gt(BrazilTranscationLogInfo::getOrderType, StaticConstant.TRANSCATION_SELECT_TYPE_DEPOSIT).or().gt(BrazilTranscationLogInfo::getOrderType, StaticConstant.TRANSCATION_SELECT_TYPE_SYS_DEPOSIT))
                        .eq(BrazilTranscationLogInfo::getOperateAmount, operateAmount)
                        .eq(BrazilTranscationLogInfo::getJoinDepositCarouse, true)
                        .eq(BrazilTranscationLogInfo::getOperateStatus, Constants.COMMON_ORDER_STATE_PASS)
                        .notIn(list != null && list.size() > 0, BrazilTranscationLogInfo::getTransactionId, list)
                        .between(BrazilTranscationLogInfo::getOperateTime, startTime + " 00:00:00", endTime + " 23:59:59")
                        .last("limit 1"));
    }

    /**
     * 获取当日充值订单已领取次数
     *
     * @param playerId  玩家ID
     * @param agentId   代理ID
     * @param list      查询的订单集合
     * @param startTime 当前日期开始时间
     * @param endTime   当前日期结束时间
     * @return 已领取订单集合
     */
    private List<BrazilTranscationLogInfo> getReceivedNumQuery(Long playerId, Long agentId, List<String> list, String startTime, String endTime) {
        return brazilTranscationLogInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                        .select(BrazilTranscationLogInfo::getOperateAmount)
                        .eq(BrazilTranscationLogInfo::getPlayerId, playerId)
                        .eq(BrazilTranscationLogInfo::getAgentId, agentId)
                        .eq(BrazilTranscationLogInfo::getOperateStatus, Constants.COMMON_ORDER_STATE_PASS)
                        .in(BrazilTranscationLogInfo::getTransactionId, list)
                        .between(BrazilTranscationLogInfo::getOperateTime, startTime + " 00:00:00", endTime + " 23:59:59"));
    }

    /**
     * 计算每个活动金额的领取次数
     *
     * @param playerId  玩家ID
     * @param agentId   代理ID
     * @param list      查询的订单集合
     * @param timeQuery 当前日期集合
     * @return 已领取订单Map
     */
    private Map<BigDecimal, Integer> getReceivedNumMap(Long playerId, Long agentId, List<String> list, TimeQueryUtil.TimeQuery timeQuery) {
        List<BrazilTranscationLogInfo> brazilTransCationLogInfoList = list != null && !list.isEmpty() ? getReceivedNumQuery(playerId, agentId,
                list, timeQuery.getStartTime(), timeQuery.getEndTime()) : null;
        Map<BigDecimal, Integer> receivedNumMap = new HashMap<>(0);
        if (brazilTransCationLogInfoList != null && !brazilTransCationLogInfoList.isEmpty()) {
            for (BrazilTranscationLogInfo brazilTranscationLogInfo : brazilTransCationLogInfoList) {
                if (receivedNumMap.containsKey(brazilTranscationLogInfo.getOperateAmount())) {
                    receivedNumMap.put(brazilTranscationLogInfo.getOperateAmount().setScale(3, RoundingMode.HALF_UP), receivedNumMap.get(brazilTranscationLogInfo.getOperateAmount()) + 1);
                } else {
                    receivedNumMap.put(brazilTranscationLogInfo.getOperateAmount(), 1);
                }
            }
        }
        return receivedNumMap;
    }

    /**
     * 活动返回
     *
     * @param brazilGameCarouseInfo 活动
     * @param player                玩家信息
     * @param timeQuery             时间区间
     * @param bindRewardsOutDtoList 返回的活动
     */
    private void dayDepositOutJson(BrazilGameCarouseInfo brazilGameCarouseInfo, PlayerRedisEntity player, TimeQueryUtil.TimeQuery timeQuery, List<DayDepositOutDto> bindRewardsOutDtoList) {
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            Integer level = 0;
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                level++;
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                //已领取次数
                Integer receivedNum = 0;
                //可领取次数
                Integer dayNum = Integer.parseInt(map.get("dayNum").toString());
                if (player != null) {
                    //今日日期
                    String startTime = timeQuery.getStartTime();
                    //判断玩家领取次数
                    Integer clickNum = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouse(brazilGameCarouseInfo.getActivityType(), level, player.getPlayerId(), startTime);
                    //判断同IP领取次数
                    Integer clickNumByIp = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouseOfIp(brazilGameCarouseInfo.getActivityType(), level, player.getIp(), startTime, player.getAgentId());
                    if (clickNumByIp > clickNum) {
                        receivedNum = clickNumByIp;
                    } else {
                        receivedNum = clickNum;
                    }
                    if (receivedNum >= dayNum) {
                        continue;
                    }
                }
                DayDepositOutDto dayDepositOutDto = new DayDepositOutDto();
                BigDecimal bigDecimal = new BigDecimal(map.get("depositAmountLimit").toString()).setScale(3, RoundingMode.HALF_UP);
                dayDepositOutDto.setReceivedNum(receivedNum);
                dayDepositOutDto.setDayNum(dayNum);
                dayDepositOutDto.setDepositAmountLimit(bigDecimal);
                dayDepositOutDto.setRewardMoney(new BigDecimal(map.get("rewardMoney").toString()));
                bindRewardsOutDtoList.add(dayDepositOutDto);
            }
        }
    }
}
