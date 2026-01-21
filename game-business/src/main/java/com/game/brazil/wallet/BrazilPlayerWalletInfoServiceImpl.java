package com.game.brazil.wallet;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWithdrawalFree;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWithdrawalFreeMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

@Service
public class BrazilPlayerWalletInfoServiceImpl extends ServiceImpl<BrazilPlayerWalletInfoMapper, BrazilPlayerWalletInfo> implements BrazilPlayerWalletInfoService {


    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;

//    @Resource
//    private BrazilPlayerWithdrawalFreeMapper brazilPlayerWithdrawalFreeMapper;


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
        BigDecimal afterBalance = beforeBalance.add(operateAmount);
        //如果操作后余额小于0 则余额不足
        if (afterBalance.compareTo(BigDecimal.ZERO) < 0) {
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
        operateAmount = operateAmount.compareTo(BigDecimal.ZERO) == -1 ? operateAmount.negate() : operateAmount;
        logEntity.setOperateAmount(operateAmount);
        logEntity.setBalanceAfter(afterBalance);
        logEntity.setOperateType(dto.getOperateType());
        logEntity.setOperator(dto.getOperator());
        logEntity.setOperateTime(new Date());
        logEntity.setOperateDate(logEntity.getOperateTime());
        logEntity.setOperateSource(dto.getOperateSource());
        logEntity.setGameTransactionPkId(dto.getTransactionId());
        logEntity.setOperateInformathion(dto.getRemark());
        brazilCoinChangeLogMapper.insert(logEntity);

        //返回类
        OpPlayerBalanceOutDto outDto = new OpPlayerBalanceOutDto();
        outDto.setPlayerId(playerWalletInfo.getPlayerId());
        outDto.setOpAmount(operateAmount);
        outDto.setBeforeBalance(beforeBalance);
        outDto.setAfterBalance(afterBalance);
        outDto.setOpAccount(dto.getOperator());
        return outDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpPlayerBalanceOutDto opPlayerWithdrawalMoney(OpPlayerBalanceInDto dto) {
        BrazilPlayerWalletInfo playerWalletInfo = this.getPlayerWalletInfoForUpdate(dto.getPlayerId());
        if (playerWalletInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1065);
        }
//        BigDecimal withdrawalFreeLimit = BigDecimal.ZERO;
//        BrazilPlayerWithdrawalFree playerWithdrawalFree = brazilPlayerWithdrawalFreeMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerWithdrawalFree>()
//                .eq(BrazilPlayerWithdrawalFree::getPlayerId, dto.getPlayerId())
//                .last(" for update "));
//        if (playerWithdrawalFree == null) {
//            throw new ServiceBaseException("当前可提现额度" + withdrawalFreeLimit + "剩余额度24小时后可提现");
//        } else {
//            withdrawalFreeLimit = playerWithdrawalFree.getWithdrawalFreeLimit();
//        }
        BigDecimal beforeBalance = playerWalletInfo.getWithdrawalMoney();
        BigDecimal operateAmount = dto.getOpAmount();
        BigDecimal afterBalance = beforeBalance.add(operateAmount);
        //可提现额度
//        if (operateAmount.negate().compareTo(withdrawalFreeLimit) > 0) {
//            throw new ServiceBaseException("当前可提现额度" + withdrawalFreeLimit + "剩余额度24小时后可提现");
//        }
        //如果操作后余额小于0 则余额不足
        if (afterBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
        }
        //更新玩家钱包余额
        playerWalletInfo.setWithdrawalMoney(afterBalance);
        this.updateById(playerWalletInfo);
        //更新免费提现额度
//        playerWithdrawalFree.setWithdrawalFreeLimit(withdrawalFreeLimit.add(operateAmount));
//        brazilPlayerWithdrawalFreeMapper.updateById(playerWithdrawalFree);

        //创建金币日志
        BrazilCoinChangeLog logEntity = new BrazilCoinChangeLog();
        logEntity.setPlayerId(dto.getPlayerId());
        logEntity.setAgentId(dto.getAgentId());
        logEntity.setBalanceBefore(beforeBalance);
        operateAmount = operateAmount.compareTo(BigDecimal.ZERO) < 0 ? operateAmount.negate() : operateAmount;
        logEntity.setOperateAmount(operateAmount);
        logEntity.setBalanceAfter(afterBalance);
        logEntity.setOperateType(dto.getOperateType());
        logEntity.setOperator(dto.getOperator());
        logEntity.setOperateTime(new Date());
        logEntity.setOperateDate(logEntity.getOperateTime());
        logEntity.setOperateSource(dto.getOperateSource());
        logEntity.setGameTransactionPkId(dto.getTransactionId());
        logEntity.setOperateInformathion(dto.getRemark());
        brazilCoinChangeLogMapper.insert(logEntity);

        //返回类
        OpPlayerBalanceOutDto outDto = new OpPlayerBalanceOutDto();
        outDto.setPlayerId(playerWalletInfo.getPlayerId());
        outDto.setOpAmount(operateAmount);
        outDto.setBeforeBalance(beforeBalance);
        outDto.setAfterBalance(afterBalance);
        outDto.setOpAccount(dto.getOperator());
        return outDto;
    }

}
