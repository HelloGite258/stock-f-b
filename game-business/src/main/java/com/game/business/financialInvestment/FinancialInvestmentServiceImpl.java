package com.game.business.financialInvestment;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.channel.ChannelService;
import com.game.brazil.channel.dto.ChannelUpInDto;
import com.game.business.financialInvestment.dto.out.FinancialInvestmentConfigOutDto;
import com.game.business.financialInvestment.dto.out.FinancialInvestmentOutDto;
import com.game.business.financialInvestment.mapper.FinancialInvestmentMapper;
import com.game.business.getActivities.GetActivitiesService;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilFinancialInvestment;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilFinancialInvestmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class FinancialInvestmentServiceImpl implements FinancialInvestmentService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BrazilFinancialInvestmentMapper brazilFinancialInvestmentMapper;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private FinancialInvestmentMapper financialInvestmentMapper;

    @Resource
    private ChannelService channelService;

    @Override
    public List<FinancialInvestmentOutDto> getFinancialInvestmentConfig(Long agentId) {
        List<FinancialInvestmentOutDto> dto = new ArrayList<>();
        //活动信息查询
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_FINANCIAL_INVESTMENT, agentId, 0);
        try {
            Long playerId = ThreadLocalUserData.getUser().getPlayerId();
            financialInvestmentJson(dto, brazilGameCarouseInfo, playerId, agentId);
        } catch (Exception e) {
            financialInvestmentJson(dto, brazilGameCarouseInfo, null, agentId);
        }
        return dto;
    }

    @Override
    @Transactional
    public void getFinancialInvestmentReceive(Integer activityType) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        //活动信息查询
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_FINANCIAL_INVESTMENT, brazilPlayerInfo.getSiteId(), 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });
            //查询投资记录
            LambdaQueryWrapper<BrazilFinancialInvestment> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BrazilFinancialInvestment::getAgentId, brazilPlayerInfo.getAgentId());
            wrapper.eq(BrazilFinancialInvestment::getPlayerId, brazilPlayerInfo.getId());
            wrapper.eq(BrazilFinancialInvestment::getInvestmentState, true);
            wrapper.eq(BrazilFinancialInvestment::getInvestmentType, activityType);
            wrapper.last("limit 1");
            List<BrazilFinancialInvestment> brazilFinancialInvestments = brazilFinancialInvestmentMapper.selectList(wrapper);
            if (CollectionUtils.isNotEmpty(brazilFinancialInvestments)) {
                Map<String, String> map = mapList.get(activityType - 1);
                //投资金额
                BigDecimal investmentAmount = new BigDecimal(map.get("investmentAmount"));
                if (investmentAmount.compareTo(brazilFinancialInvestments.get(0).getInvestmentAmount()) != 0) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
                }
                //获取投资开始到现在相差天数
                Date investmentStartTime = brazilFinancialInvestments.get(0).getInvestmentStartTime();
                Long differenceSky = getDifferenceInDays(investmentStartTime, new Date());
                List<Map<String, String>> jsonArraysList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(map.get("paramList"))), new TypeReference<List<Map<String, String>>>() {
                });
                Integer operateType = 1;
                for (Map<String, String> paramListMap : jsonArraysList) {
                    //判断投资开始时间相隔天数与投资周期是否相等
                    if (differenceSky.equals(Long.valueOf(paramListMap.get("rebateCycle")))) {
//                            Integer collectionNumber = financialInvestmentMapper.getIpCollectionRecord(agentId, operateType, ThreadLocalUserData.getUserIp());
//                            if (collectionNumber > 0) {
//                                throw new ServiceBaseException(ServiceErrorCode.ERROR1078);
//                            }
                        Integer collectionNumber = financialInvestmentMapper.getPlayerCollectionRecord(brazilFinancialInvestments.get(0).getId(), operateType);
                        if (collectionNumber > 0) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
                        }
                        //打码倍数
                        BigDecimal betAmountOdd = new BigDecimal(map.get("betAmountOdd"));
                        //回报倍率
                        BigDecimal rebate = new BigDecimal(paramListMap.get("rebate"));
                        //奖励金额 加setScale防止精度丢失
                        BigDecimal rewardMoney = investmentAmount.multiply(rebate).multiply(new BigDecimal(0.01)).setScale(2, BigDecimal.ROUND_FLOOR);
                        //设置订单id
                        String txId = MD5Util.MD5Encode(brazilPlayerInfo.getId() + ":" + new Date().getTime(), "utf8");
                        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                        opPlayerBalanceInDto.setTransactionId(txId);
                        opPlayerBalanceInDto.setPlayerId(brazilPlayerInfo.getId());
                        opPlayerBalanceInDto.setAgentId(brazilPlayerInfo.getAgentId());
                        opPlayerBalanceInDto.setOpAmount(rewardMoney);
                        opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
                        opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
                        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_FINANCIAL_INVESTMENT);
                        opPlayerBalanceInDto.setOperator("Financial Investment");
                        opPlayerBalanceInDto.setOperateSource("Financial Investment Reward Amount" + rewardMoney);
                        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                        //金币 福利日志 修改余额
                        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                        if (betAmountOdd.compareTo(BigDecimal.ZERO) > 0) {
                            //增加打码
                            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                                    brazilPlayerInfo.getAgentId(),
                                    brazilPlayerInfo.getId(),
                                    rewardMoney,
                                    BigDecimal.ZERO,
                                    betAmountOdd,
                                    BaseConstants.CAROUSE_TYPE_FINANCIAL_INVESTMENT,
                                    false);
                        }
                        financialInvestmentMapper.addPlayerCollectionRecord(
                                brazilPlayerInfo.getAgentId(),
                                brazilPlayerInfo.getId(),
                                ThreadLocalUserData.getUser().getCustId(),
                                brazilFinancialInvestments.get(0).getId(),
                                rewardMoney,
                                operateType,
                                ThreadLocalUserData.getUserIp());
                        if (operateType.equals(jsonArraysList.size())) {
                            brazilFinancialInvestments.get(0).setInvestmentState(false);
                            brazilFinancialInvestmentMapper.updateById(brazilFinancialInvestments.get(0));
                        }
                    }
                    operateType++;
                }
            }
        }
    }

    @Override
    public String getFinancialInvestmentParticipate(Integer activityType, Long payType) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        //活动信息查询
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(BaseConstants.CAROUSE_TYPE_FINANCIAL_INVESTMENT, brazilPlayerInfo.getSiteId(), 0);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
            });

            Map<String, String> map = mapList.get(activityType - 1);
            //投资金额
            BigDecimal investmentAmount = new BigDecimal(map.get("investmentAmount"));
            if (investmentAmount.compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
            }
            ChannelUpInDto cup = new ChannelUpInDto();
            cup.setMoney(investmentAmount);
            cup.setPay_type(payType);
            return channelService.topUp(1, cup);
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
    }


    private void financialInvestmentJson(List<FinancialInvestmentOutDto> dto, BrazilGameCarouseInfo brazilGameCarouseInfo, Long playerId, Long agentId) {
        try {
            if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
                List<Map<String, String>> mapList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(brazilGameCarouseInfo.getParams())), new TypeReference<List<Map<String, String>>>() {
                });
                Map<Integer, BrazilFinancialInvestment> financialMap = new HashMap<>(0);
                if (playerId != null) {
                    //查询投资记录
                    LambdaQueryWrapper<BrazilFinancialInvestment> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(BrazilFinancialInvestment::getAgentId, agentId);
                    wrapper.eq(BrazilFinancialInvestment::getPlayerId, playerId);
                    wrapper.eq(BrazilFinancialInvestment::getInvestmentState, true);
                    List<BrazilFinancialInvestment> brazilFinancialInvestments = brazilFinancialInvestmentMapper.selectList(wrapper);
                    if (brazilFinancialInvestments != null) {
                        for (BrazilFinancialInvestment brazilFinancialInvestment : brazilFinancialInvestments) {
                            financialMap.put(brazilFinancialInvestment.getInvestmentType(), brazilFinancialInvestment);
                        }
                    }
                }

                Integer activityType = 1;
                for (Map<String, String> maps : mapList) {
                    //投资金额
                    BigDecimal investmentAmount = new BigDecimal(maps.get("investmentAmount"));
                    FinancialInvestmentOutDto financialInvestmentOutDto = new FinancialInvestmentOutDto();
                    financialInvestmentOutDto.setInvestmentAmount(investmentAmount);
                    financialInvestmentOutDto.setActivityType(activityType);
                    //获取投资开始到现在相差天数
                    Long differenceSky = 0L;
                    //判断玩家投资状态
                    BrazilFinancialInvestment brazilFinancialInvestment = null;
                    if (financialMap.containsKey(activityType)) {
                        brazilFinancialInvestment = financialMap.get(activityType);
                        Date investmentStartTime = brazilFinancialInvestment.getInvestmentStartTime();
                        differenceSky = getDifferenceInDays(investmentStartTime, new Date());
                        financialInvestmentOutDto.setInvestmentState(true);
                    }
                    List<Map<String, String>> jsonArraysList = JSON.parseObject(JSON.toJSONString(JSONArray.parseArray(maps.get("paramList"))), new TypeReference<List<Map<String, String>>>() {
                    });
                    Integer operateType = 1;
                    for (Map<String, String> map : jsonArraysList) {
                        FinancialInvestmentConfigOutDto financialInvestmentConfigOutDto = new FinancialInvestmentConfigOutDto();
                        //回报倍率
                        BigDecimal rebate = new BigDecimal(map.get("rebate"));
                        financialInvestmentConfigOutDto.setRebate(rebate);
                        //计算当前玩家可领取金额
                        if (differenceSky.equals(Long.valueOf(map.get("rebateCycle"))) && brazilFinancialInvestment != null) {
                            //查询玩家是否已领取
                            Integer collectionNumber = financialInvestmentMapper.getPlayerCollectionRecord(brazilFinancialInvestment.getId(), operateType);
                            if (collectionNumber == 0) {
                                financialInvestmentOutDto.setReceiveAmount(investmentAmount.multiply(rebate).multiply(new BigDecimal(0.01)));
                            }
                        }
                        //回报周期
                        financialInvestmentConfigOutDto.setRebateCycle(Integer.valueOf(map.get("rebateCycle")));
                        financialInvestmentOutDto.getFinancialInvestmentConfigOutDtoList().add(financialInvestmentConfigOutDto);
                        operateType++;
                    }
                    activityType++;
                    dto.add(financialInvestmentOutDto);
                }
            }
        } catch (Exception e) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1097);
        }
    }

    private static Long getDifferenceInDays(Date startDate, Date endDate) {
        LocalDate startLocalDate = startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate endLocalDate = endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return ChronoUnit.DAYS.between(startLocalDate, endLocalDate);
    }
}
