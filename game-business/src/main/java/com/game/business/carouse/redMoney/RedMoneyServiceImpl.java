package com.game.business.carouse.redMoney;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.redMoney.dto.ReqMoneyQueryOutDto;
import com.game.business.depositBonus.dto.DepositBonusOutDto;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.IpUtils;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.redMoney.RedMoneyParamDto;
import org.jeecg.modules.brazil.log.verificationOfWithdrawalLog.service.BrazilVerificationOfWithdrawalLogService;
import org.jeecg.modules.brazil.log.welfareDeliveryLog.BrazilWelfareDeliveryLogsService;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RedMoneyServiceImpl implements RedMoneyService{
    @Resource
    private GameCarouseInfoService gameCarouseInfoService;
    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;
    @Resource
    RedisUtil redisUtil;
    @Override
    public ReqMoneyQueryOutDto queryRedMoney() throws ParseException {
        //获取活动列表
        List<GameCarouseInfoOutDto> carouseInfoOutDtoList=gameCarouseInfoService.gameCarouseInfoList(ThreadLocalUserData.getAgent().getId());
        //红包雨活动信息
        GameCarouseInfoOutDto outDto=null;
        for (GameCarouseInfoOutDto dto : carouseInfoOutDtoList) {
            if(dto.getActivityType().equals(BaseConstants.CAROUSE_TYPE_RED_MONEY_REWARD)){
                outDto=dto;
            }
        }
        if(outDto==null){
            return null;
        }
        ReqMoneyQueryOutDto dto=new ReqMoneyQueryOutDto();
        Date nowTime=new Date();
        dto.setNowTime(TimeUtils.dateToStr(nowTime));
        RedMoneyParamDto paramDto = JSONArray.parseArray(outDto.getParams(), RedMoneyParamDto.class).get(0);
        dto.setParamDto(paramDto);
        dto.setCarouseId(outDto.getId());
        List<String> times=paramDto.getTriggerTime();
        //今日日期
        String nowDate=TimeUtils.getNowTime();
        Long avgTime=null;//差值
        String triggerTime="";
        //遍历时间集合-排序
        List<Long> dateList=new ArrayList<>();
        for (String time : times) {
            String formatTime=nowDate+" "+time+":00";
            Date configDate= TimeUtils.strToDate2(formatTime);
            dateList.add(configDate.getTime());
        }
        dateList=dateList.stream().sorted(Long::compareTo).collect(Collectors.toList());
        log.info(dateList.toString());
        for(int i = 0;i<dateList.size();i++){
            Long time=dateList.get(i);
            Date configDate= TimeUtils.timestampToDate(time);
            Long avg=configDate.getTime()-nowTime.getTime();
            //判断是否在生效期内
            if(avg>=-60*1000&&avg<=0){
                dto.setIsTrigger(true);
                triggerTime=TimeUtils.dateToStrByFormat(configDate,"HH:mm");
                if(i==dateList.size()-1){
                    Date first=new Date(dateList.get(0));
                    Calendar calendar = new GregorianCalendar();
                    calendar.setTime(first);
                    // 把日期往后增加一天,整数  往后推,负数往前移动
                    calendar.add(Calendar.DATE, 1);
                    // 这个时间就是日期往后推一天的结果
                    first = calendar.getTime();
                    avg=first.getTime()-nowTime.getTime();
                    dto.setNextTriggerTime(TimeUtils.dateToStr(first));
                }else{
                    Date date=new Date(dateList.get(i+1));
                    avg=date.getTime()-nowTime.getTime();
                    dto.setNextTriggerTime(TimeUtils.dateToStr(date));
                }
                dto.setTimeLeft(avg/1000);
            }else{
                //判断是否离得最近
                if(avgTime==null||(avg<0?avg<avgTime:avgTime>0?avg<avgTime:avg>avgTime)){
                    avgTime=avg;
                    if(avg<0){
                        Calendar calendar = new GregorianCalendar();
                        calendar.setTime(configDate);
                        // 把日期往后增加一天,整数  往后推,负数往前移动
                        calendar.add(Calendar.DATE, 1);
                        // 这个时间就是日期往后推一天的结果
                        configDate = calendar.getTime();
                        dto.setNextTriggerTime(TimeUtils.dateToStr(configDate));
                        Long val=configDate.getTime()-nowTime.getTime();
                        Long s=val/1000;
                        dto.setTimeLeft(s);
                    }else{
                        dto.setNextTriggerTime(TimeUtils.dateToStr(configDate));
                        Long s=avg/1000;
                        dto.setTimeLeft(s);
                    }

                }
            }

        }
        //查询本轮是否领取
        if(dto.getIsTrigger()){
            String cacheKey= CacheConstant.BRAZIL_API_RED_MONEY_CACHE_KEY+triggerTime+":"+ThreadLocalUserData.getUser().getPlayerId();
            dto.setIsClick(redisUtil.hasKey(cacheKey));
            dto.setTiggerTime(triggerTime);
        }
        return dto;
    }

    @Override
    public BigDecimal getRedMoneyReward(HttpServletRequest request) throws ParseException {
        //获取活动列表
        ReqMoneyQueryOutDto outDto=queryRedMoney();
        if(outDto==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
        }
        if(!outDto.getIsTrigger()){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
        }
        //奖励是否领取
        if(outDto.getIsClick()){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
        }
        //获取活动配置
        RedMoneyParamDto paramDto=outDto.getParamDto();
        //随机奖励金额
        BigDecimal rewardMoney= RandomUtils.makeRandom(Float.parseFloat(paramDto.getMinReward().toString()),Float.parseFloat(paramDto.getMaxReward().toString()),0);
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        //操作玩家余额
        OpPlayerBalanceInDto dto=new OpPlayerBalanceInDto();
        //设置订单id
        String txId = MD5Util.MD5Encode(player.getPlayerId() + ":" + System.currentTimeMillis(), "utf8");
        dto.setTransactionId(txId);
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        dto.setOpAmount(rewardMoney);
        dto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_RED_MONEY);
        dto.setOperateSource("Gift Red Envelopes");
        dto.setOperator("SYSTEM");
        dto.setCarouseId(outDto.getCarouseId());
        dto.setClickIp(IpUtils.getIpAddr(request));
        dto.setDeviceId(request.getHeader("did"));
        brazilPlayerWalletInfoService.opPlayerBalance(dto);
        //判断打码
        if(paramDto.getBetAmountLimit().compareTo(BigDecimal.ZERO)==1){
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    player.getAgentId(),
                    player.getPlayerId(),
                    rewardMoney,
                    BigDecimal.ZERO,
                    paramDto.getBetAmountLimit(),
                    BaseConstants.CAROUSE_TYPE_RED_MONEY_REWARD,
                    false
            );
        }
        //设置领取缓存 一个小时
        String cacheKey= CacheConstant.BRAZIL_API_RED_MONEY_CACHE_KEY+outDto.getTiggerTime()+":"+ThreadLocalUserData.getUser().getPlayerId();
        redisUtil.set(cacheKey,rewardMoney,3600);

        return rewardMoney;
    }
}
