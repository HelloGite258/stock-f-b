package com.game.business.wallet.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class BrazilPlayerWalletInfoServiceImpl extends ServiceImpl<BrazilPlayerWalletInfoMapper, BrazilPlayerWalletInfo> implements BrazilPlayerWalletInfoService {



    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;


    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Override
    public BrazilPlayerWalletInfo getPlayerWalletInfoForUpdate(Long playerId) {
        if (playerId == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1064);
        }
        return this.getOne(
                new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                        .eq(BrazilPlayerWalletInfo::getPlayerId, playerId)
                        .last(" for update ")
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpPlayerBalanceOutDto opPlayerBalance(OpPlayerBalanceInDto dto) {
        BrazilPlayerWalletInfo playerWalletInfo = this.getPlayerWalletInfoForUpdate(dto.getPlayerId());
        if (playerWalletInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1065);
        }
        BigDecimal beforeBalance = playerWalletInfo.getMoney();
        BigDecimal operateAmount = dto.getOpAmount();
        BigDecimal afterBalance= beforeBalance.add(operateAmount);
        //如果操作后余额小于0 则余额不足
        if(afterBalance.compareTo(BigDecimal.ZERO) < 0){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
        }
        //更新玩家钱包余额
        playerWalletInfo.setMoney(afterBalance);
        this.updateById(playerWalletInfo);
        //创建金币日志
        BrazilCoinChangeLog logEntity = new BrazilCoinChangeLog();
        logEntity.setPlayerId(dto.getPlayerId());
        logEntity.setAgentId(dto.getAgentId());
        logEntity.setBalanceBefore(beforeBalance);
        operateAmount=operateAmount.compareTo(BigDecimal.ZERO)==-1?operateAmount.negate():operateAmount;
        logEntity.setOperateAmount(operateAmount);
        logEntity.setBalanceAfter(afterBalance);
        logEntity.setOperateType(dto.getOperateType());
        logEntity.setOperator(dto.getOperator());
        logEntity.setOperateTime(new Date());
        logEntity.setOperateDate(logEntity.getOperateTime());
        logEntity.setOperateSource(dto.getOperateSource());
        logEntity.setGameTransactionPkId(dto.getTransactionId());
        logEntity.setOperateInformathion(dto.getRemark());
        logEntity.setGameType(dto.getGameType());
        logEntity.setGameId(dto.getGameId());
        logEntity.setGamePeriode(dto.getGamePeriode());

        brazilCoinChangeLogMapper.insert(logEntity);
        //返回类
        OpPlayerBalanceOutDto outDto=new OpPlayerBalanceOutDto();
        //增加对应福利记录
        if(dto.getCarouseId()!=null){
            BrazilWelfareDeliveryLogsEntity deliveryLog=new BrazilWelfareDeliveryLogsEntity();
            deliveryLog.setPlayerId(dto.getPlayerId());
            deliveryLog.setAgentId(dto.getAgentId());
            deliveryLog.setWelfareType(dto.getCarouseType());
            deliveryLog.setOperateAmount(operateAmount);
            deliveryLog.setStatisticalDate(LocalDate.now());
            deliveryLog.setStatisticalTime(LocalDateTime.now());
            deliveryLog.setClickTime(LocalDateTime.now());
            deliveryLog.setStatus(1);
            deliveryLog.setTxid(dto.getTransactionId());
            deliveryLog.setRewardLevel(dto.getRewardLevel());
            deliveryLog.setClickIp(dto.getClickIp());
            deliveryLog.setDeviceId(dto.getDeviceId());
            deliveryLog.setTotalDepositAmount(dto.getDepositAmount());
            deliveryLog.setOrderStatus(true);
            welfareDeliveryLogsMapper.insert(deliveryLog);
            outDto.setId(deliveryLog.getId());
        }
        outDto.setPlayerId(playerWalletInfo.getPlayerId());
        outDto.setOpAmount(operateAmount);
        outDto.setBeforeBalance(beforeBalance);
        outDto.setAfterBalance(afterBalance);
        outDto.setOpAccount(dto.getOperator());
        return outDto;
    }

    @Transactional(rollbackFor = Exception.class)
    public OpPlayerBalanceOutDto refundBalance(OpPlayerBalanceInDto dto,BigDecimal fee){
        OpPlayerBalanceOutDto outDto = this.opPlayerBalance(dto);
        //返回玩家的提现手续费
        if (fee.compareTo(BigDecimal.ZERO) == 1) {
            BrazilPlayerWalletInfo walletInfo = this.getPlayerWalletInfoForUpdate(dto.getPlayerId());
            walletInfo.setWithdrawalFreeLimit(walletInfo.getWithdrawalFreeLimit().add(fee));
            this.updateById(walletInfo);
        }
        return outDto;
    }
}
