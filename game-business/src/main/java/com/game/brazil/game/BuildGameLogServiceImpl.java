package com.game.brazil.game;

import cn.hutool.core.util.RandomUtil;
import com.YLZ.game.constants.BaseConstants;
import com.alibaba.nacos.common.utils.UuidUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAgentInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class BuildGameLogServiceImpl implements BuildGameLogService{


    @Resource
    BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;
    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Resource
    BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;
    @Resource
    BrazilUserBindPlayerInfoMapper brazilUserBindPlayerInfoMapper;
    @Resource
    BrazilUserBindPlayerCoinLogMapper brazilUserBindPlayerCoinLogMapper;
    @Resource
    BrazilAgentChannelChangeBalanceLogMapper brazilAgentChannelChangeBalanceLogMapper;
    @Resource
    BrazilAgentInfoMapper brazilAgentInfoMapper;

    @Override
    @Transactional
    public void buildGameLogByPlayer(Long playerId, BigDecimal amount) {
        //金额判断
        if(amount.compareTo(new BigDecimal(10))==-1){
            throw new ServiceBaseException("操作金额不能小于10");
        }
        BrazilPlayerInfo playerInfo=brazilPlayerInfoMapper.selectById(playerId);
        if(playerInfo==null){
            throw new ServiceBaseException("玩家不存在!");
        }
        if(playerInfo.getDepositNum()==null||playerInfo.getDepositNum()<1){
            throw new ServiceBaseException("玩家未充值过!");
        }
        BrazilPlayerWalletInfo walletInfo=brazilPlayerWalletInfoMapper.queryWalletInfoForUpdate(playerId);
        if(walletInfo==null){
            throw new ServiceBaseException("玩家钱包不存在!");
        }
        //判断业务员 余额是否充足
        BrazilUserBindPlayerCoinLog userBindPlayerCoinLog=null;
        BrazilAgentChannelChangeBalanceLog agentChannelChangeBalanceLog=null;
        if(playerInfo.getWorkerId()!=null){
            BrazilUserBindPlayerInfo worker=brazilUserBindPlayerInfoMapper.selectById(playerInfo.getWorkerId());
            if(worker==null){
                throw new ServiceBaseException("业务员不存在!");
            }
            if(worker.getWithdrawBalance().compareTo(amount)==-1){
                throw new ServiceBaseException("业务员余额不足!");
            }
            BigDecimal workerBefore=worker.getWithdrawBalance();
            BigDecimal workerAfter=workerBefore.subtract(amount);
            worker.setWithdrawBalance(workerAfter);
            brazilUserBindPlayerInfoMapper.updateById(worker);
            //生成额度变化日志
            userBindPlayerCoinLog=new BrazilUserBindPlayerCoinLog();
            userBindPlayerCoinLog.setUserId(worker.getId());
            userBindPlayerCoinLog.setAgentId(worker.getAgentId());
            userBindPlayerCoinLog.setBalanceBefore(workerBefore);
            userBindPlayerCoinLog.setBalanceAfter(workerAfter);
            userBindPlayerCoinLog.setOperateAmount(amount.negate());
            userBindPlayerCoinLog.setOperateType(2);
            userBindPlayerCoinLog.setAccountType(2);
            userBindPlayerCoinLog.setOperator("系统自动出款");
            userBindPlayerCoinLog.setRemark("自动出款");

        }else{
            //寻找代理的
            AgentInfo agentInfo=brazilAgentInfoMapper.selectById(playerInfo.getAgentId());
            if(agentInfo==null){
                throw new ServiceBaseException("渠道不存在!");
            }
            if(agentInfo.getBalance().compareTo(amount)==-1){
                throw new ServiceBaseException("渠道放款余额不足!");
            }
            BigDecimal agentBefore=agentInfo.getBalance();
            BigDecimal agentAfter=agentBefore.subtract(amount);
            agentInfo.setBalance(agentAfter);
            brazilAgentInfoMapper.updateById(agentInfo);
            //生成额度变化日志
            agentChannelChangeBalanceLog = new BrazilAgentChannelChangeBalanceLog();
            agentChannelChangeBalanceLog.setAgentId(agentInfo.getId());
            agentChannelChangeBalanceLog.setAgentChannelName(agentInfo.getAgentName());
            agentChannelChangeBalanceLog.setBalanceBefore(agentBefore);
            agentChannelChangeBalanceLog.setBalanceAfter(agentAfter);
            agentChannelChangeBalanceLog.setOperateAmount(amount);
            agentChannelChangeBalanceLog.setOperateType(2);
            agentChannelChangeBalanceLog.setAccountType(1);
            agentChannelChangeBalanceLog.setOperator("系统自动出款");

        }
        //查询银行账户是否存在
        BrazilPlayerAttachBankInfo bankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId,playerId)
        );
        if(bankInfo==null){
            //为空 随机生成 银行账户
            Long count = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<>());
            Integer randomOne= RandomUtil.randomInt(1,count.intValue());
            bankInfo=brazilPlayerAttachBankInfoMapper.selectById(randomOne);
            bankInfo.setId(null);
            bankInfo.setPlayerId(playerInfo.getId());
            bankInfo.setAgentId(playerInfo.getAgentId());
            brazilPlayerAttachBankInfoMapper.insert(bankInfo);
        }
        //查找最后一笔金币日志-修改为赢
        BrazilCoinChangeLog lastCoinLog=brazilCoinChangeLogMapper.selectOne(
                new LambdaQueryWrapper<BrazilCoinChangeLog>()
                        .eq(BrazilCoinChangeLog::getPlayerId,playerInfo.getId())
                        .eq(BrazilCoinChangeLog::getAgentId,playerInfo.getAgentId())
                        .orderByDesc(BrazilCoinChangeLog::getOperateTime)
                        .last(" limit 1 ")
        );
        List<BrazilCoinChangeLog> fakeCoinList=new ArrayList<>();

        BigDecimal nowBalance=walletInfo.getMoney();
        String sourceId=lastCoinLog.getOperateSource();
        Date lastDate=lastCoinLog.getOperateTime();
        //判断金币日志是否为投注
        if (lastCoinLog.getOperateType()==3){
            //先增加派彩，加一点派彩记录
            BrazilCoinChangeLog payoffLog=new BrazilCoinChangeLog();
            BeanUtils.copyProperties(lastCoinLog,payoffLog);
            payoffLog.setId(null);
            payoffLog.setOperateType(4);
            BigDecimal addAmount=new BigDecimal(RandomUtil.randomInt(5,amount.intValue()));
            payoffLog.setOperateAmount(addAmount);
            payoffLog.setBalanceBefore(walletInfo.getMoney());
            payoffLog.setBalanceAfter(walletInfo.getMoney().add(addAmount));
            lastDate=addSeconds(lastCoinLog.getOperateTime(),1);
            payoffLog.setOperateTime(lastDate);
            payoffLog.setOperateDate(payoffLog.getOperateTime());
            sourceId=addRandomIfNumeric(sourceId);
            payoffLog.setOperateSource(sourceId);
            payoffLog.setGameTransactionPkId(sourceId);
            fakeCoinList.add(payoffLog);
            nowBalance=nowBalance.add(addAmount);
            playerInfo.setWinSumValue(playerInfo.getWinSumValue().add(addAmount));
        }else{
            throw new ServiceBaseException("当前玩家最后一笔金币日志不为投注！");
        }
        //如果当前余额不足提现余额 则 生成投注、派彩日志
        BigDecimal[] betamounts={
                new BigDecimal("0.25"),new BigDecimal("0.5"),new BigDecimal("1")
        };
        BigDecimal[] winamounts={
                new BigDecimal("0.25"),new BigDecimal("0.5"),new BigDecimal("1"),new BigDecimal("2"),new BigDecimal("2.5")
                ,new BigDecimal("3"),new BigDecimal("4"),new BigDecimal("5")
                ,new BigDecimal("3.5"),new BigDecimal("4.5"),new BigDecimal("5.5")
        };
        while (nowBalance.compareTo(amount)==-1){
            //如果当前余额不足投注最低余额时  直接增加对应的金额
            if(nowBalance.compareTo(betamounts[0])==-1){
                BrazilCoinChangeLog payoffLog=new BrazilCoinChangeLog();
                BeanUtils.copyProperties(lastCoinLog,payoffLog);
                payoffLog.setId(null);
                payoffLog.setOperateType(4);
                BigDecimal addAmount=amount;
                payoffLog.setOperateAmount(addAmount);
                payoffLog.setBalanceBefore(nowBalance);
                payoffLog.setBalanceAfter(nowBalance.add(addAmount));
                lastDate=addSeconds(lastDate,1);
                payoffLog.setOperateTime(lastDate);
                payoffLog.setOperateDate(payoffLog.getOperateTime());
                sourceId=addRandomIfNumeric(sourceId);
                payoffLog.setOperateSource(sourceId);
                payoffLog.setGameTransactionPkId(sourceId);
                fakeCoinList.add(payoffLog);
                nowBalance=nowBalance.add(addAmount);
                playerInfo.setWinSumValue(playerInfo.getWinSumValue().add(addAmount));
                break;
            }
            BrazilCoinChangeLog betLog=new BrazilCoinChangeLog();
            BeanUtils.copyProperties(lastCoinLog,betLog);
            betLog.setId(null);
            betLog.setOperateType(3);
            BigDecimal betAmount=betamounts[RandomUtil.randomInt(0,betamounts.length)];
            betLog.setOperateAmount(betAmount);
            betLog.setBalanceBefore(nowBalance);
            nowBalance=nowBalance.subtract(betAmount);
            betLog.setBalanceAfter(nowBalance);
            lastDate=addSeconds(lastDate,1);
            betLog.setOperateTime(lastDate);
            betLog.setOperateDate(betLog.getOperateTime());
            sourceId=addRandomIfNumeric(sourceId);
            betLog.setOperateSource(sourceId);
            betLog.setGameTransactionPkId(sourceId);
            fakeCoinList.add(betLog);
            playerInfo.setBetSumValue(playerInfo.getBetSumValue().add(betAmount));
            //生成一个随机数  判断是否赢
            Integer randomNum=RandomUtil.randomInt(0,10);
            if(randomNum<3){//赢
                BrazilCoinChangeLog payLog=new BrazilCoinChangeLog();
                BeanUtils.copyProperties(betLog,payLog);
                payLog.setId(null);
                payLog.setOperateType(4);
                BigDecimal payoff=winamounts[RandomUtil.randomInt(0,winamounts.length)];
                payLog.setOperateAmount(payoff);
                payLog.setBalanceBefore(nowBalance);
                nowBalance=nowBalance.add(payoff);
                payLog.setBalanceAfter(nowBalance);
                payLog.setOperateTime(lastDate);
                payLog.setOperateDate(payLog.getOperateTime());
                String sourceIdPayoff=addRandomIfNumeric(sourceId);
                payLog.setOperateSource(sourceIdPayoff);
                payLog.setGameTransactionPkId(sourceIdPayoff);
                fakeCoinList.add(payLog);
                playerInfo.setWinSumValue(playerInfo.getWinSumValue().add(payoff));
            }

        }
        for (BrazilCoinChangeLog coinChangeLog : fakeCoinList) {
            brazilCoinChangeLogMapper.insert(coinChangeLog);
        }

        Date reqDate=addSeconds(lastDate,RandomUtil.randomInt(30,120));
        BigDecimal beforeAmount=nowBalance;
        BigDecimal afterAmount=nowBalance.subtract(amount);

        // 设置订单id
        String txId = MD5Util.MD5Encode(playerInfo.getId() + ":" + new Date().getTime(), "utf8");
        if (txId.length() >= 30) {
            txId = txId.substring(0, 29);
        }
        //生成提现金币日志
        BrazilCoinChangeLog withdrawLog=new BrazilCoinChangeLog();
        withdrawLog.setPlayerId(playerInfo.getId());
        withdrawLog.setAgentId(playerInfo.getAgentId());
        withdrawLog.setBalanceBefore(beforeAmount);
        withdrawLog.setBalanceAfter(afterAmount);
        withdrawLog.setOperateAmount(amount);
        withdrawLog.setOperateType(7);
        withdrawLog.setOperateTime(reqDate);
        withdrawLog.setOperateDate(reqDate);
        withdrawLog.setOperateSource("玩家提现");
        withdrawLog.setGameTransactionPkId(txId);
        brazilCoinChangeLogMapper.insert(withdrawLog);

        //插入提现记录
        // 生成订单信息
        BrazilTranscationLogInfo log = new BrazilTranscationLogInfo();
        log.setPlayerId(playerInfo.getId());
        log.setAgentId(playerInfo.getAgentId());
        log.setPlayerAccount(playerInfo.getCustId());
        log.setCurrency(playerInfo.getCurrencyCode());
        log.setOrderType(BaseConstants.DW_COMMON_WITHDRAW);
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_SUCCESS);
        log.setOperateAfterBalance(afterAmount);
        log.setOperateBeforeBalance(beforeAmount);
        log.setChannelType(bankInfo.getChannelType());
        // 玩家银行信息
        log.setTargetSourceBank(bankInfo.getBankName());
        log.setTargetSourceBankAccountName(bankInfo.getRealName());
        log.setTargetSourceBankAccountNum(bankInfo.getBankCode());
        log.setTargetSourceBankAccountPix(bankInfo.getPix());

        log.setTransactionId(txId);
        log.setProcessGroupIdx(playerInfo.getPlayerGroup());

        BigDecimal totalIn = BigDecimal.ZERO;
        BigDecimal totalOut = amount;
        if (playerInfo.getTotalin() != null) {
            totalIn = totalIn.add(playerInfo.getTotalin());
        }

        if (playerInfo.getTotalout() != null) {
            totalOut = totalOut.add(playerInfo.getTotalout());
        }

        log.setRiskOrder(totalOut.compareTo(totalIn.multiply(new BigDecimal(3))) > -1);
        log.setExchangeDeductionFee(BigDecimal.ZERO);
        log.setExchangeFeeOdd(BigDecimal.ZERO);
        // 实际金额 - 提现手续费
        log.setOperateRealAmount(amount);
        // 实际金额 - 提现手续费
        log.setOperateAmount(amount);
        log.setPlayerIp("-");
        log.setOperatorAccount("System");
        log.setRemark("自动出款");
        log.setIsCallback(true);
        log.setIsRead(true);
        log.setIsPayment(true);
        //生成三方的虚拟订单号
        String third="F"+formatDate(reqDate)+"6"+ UuidUtils.generateUuid().replaceAll("-","").substring(0,6);
        log.setThirdTransactionId(third);
        log.setOperateTime(reqDate);
        log.setOperatorTime(addSeconds(reqDate,RandomUtil.randomInt(15,60)));
        log.setGetTime(addSeconds(log.getOperatorTime(),RandomUtil.randomInt(15,60)));
        brazilTranscationLogInfoMapper.insert(log);
        //更新玩家的提现次数
        playerInfo.setWithdrawNum(playerInfo.getWithdrawNum()+1);
        playerInfo.setTotalout(playerInfo.getTotalout().add(amount));
        brazilPlayerInfoMapper.updateById(playerInfo);

        walletInfo.setMoney(afterAmount);
        brazilPlayerWalletInfoMapper.updateById(walletInfo);
        if(agentChannelChangeBalanceLog!=null){
            agentChannelChangeBalanceLog.setOperateTime(log.getOperatorTime());
            agentChannelChangeBalanceLog.setOperateDate(log.getOperatorTime());
            brazilAgentChannelChangeBalanceLogMapper.insert(agentChannelChangeBalanceLog);
        }
        if(userBindPlayerCoinLog!=null){
            userBindPlayerCoinLog.setOperateTime(log.getOperatorTime());
            userBindPlayerCoinLog.setOperateDate(log.getOperatorTime());
            brazilUserBindPlayerCoinLogMapper.insert(userBindPlayerCoinLog);
        }

    }
    public static String formatDate(Date date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(formatter);
    }

    public static void main(String[] args) {
        log.info(String.valueOf(RandomUtil.randomInt(5,10)));
    }

    /**
     * 增加date类型秒数
     * @param date
     * @param seconds
     * @return
     */
    public static Date addSeconds(Date date, int seconds) {
        Instant instant = date.toInstant().plusSeconds(seconds);
        return Date.from(instant);
    }

    /**
     * 判断字符串是否纯数字，如果是则在其基础上增加一个100~100000之间的随机数
     * @param input 输入字符串
     * @return 原字符串不是纯数字 -> 返回原字符串；是纯数字 -> 返回加上随机数后的结果
     */
    public static String addRandomIfNumeric(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // 判断是否为纯数字（正则方式）
        if (input.matches("\\d+")) {
            long number = Long.parseLong(input);
            int randomValue = new Random().nextInt(100001 - 100) + 100; // 100 ~ 100000
            return String.valueOf(number + randomValue);
        } else {
            return input;
        }
    }
}
