package com.game.brazil.user.game;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import com.game.config.ThreadLocalUserData;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;

@Slf4j
@Service
public class UserGameServiceImpl implements UserGameService {


    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;


    @Override
    public OrderHistoryOutDto getWithdrawalOrder() {
        OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
        BrazilTranscationLogInfo brazilTranscationLogInfo = brazilTranscationLogInfoMapper.selectOne(new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                .eq(BrazilTranscationLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilTranscationLogInfo::getOrderType, 2)
                .eq(BrazilTranscationLogInfo::getOperateStatus, 0)
                .orderByDesc(BrazilTranscationLogInfo::getOperateTime)
                .last(" limit 1"));
        if (brazilTranscationLogInfo != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (brazilTranscationLogInfo.getOperateTime() != null) {
                orderHistoryOutDto.setCreateTime(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
            }
            orderHistoryOutDto.setAddOrder(brazilTranscationLogInfo.getTransactionId());
            orderHistoryOutDto.setTakeOrder(brazilTranscationLogInfo.getThirdTransactionId());
            orderHistoryOutDto.setMoney(brazilTranscationLogInfo.getOperateAmount());
            orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
            orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceBankAccountNum().substring(0, 4) + "****");
            orderHistoryOutDto.setTrueMoney(brazilTranscationLogInfo.getOperateRealAmount());
        }
        return orderHistoryOutDto;
    }

}
