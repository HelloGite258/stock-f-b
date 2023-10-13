package com.game.business.withdrawal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.transaction.dto.TransactionOutDto;
import com.game.business.transaction.mapper.TransactionMapper;
import com.game.business.withdrawal.dto.WithdrawalInDto;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoLoginException;
import com.game.err.ServiceException;
import com.game.utils.ExchangeRate;
import com.game.utils.MD5Util;
import org.jeecg.modules.brazil.base.constants.BaseConstants;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.currency.entity.CurrencyInfo;
import org.jeecg.modules.system.mapper.brazil.currency.mapper.BrazilCurrencyInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
public class WithdrawalServiceImpl implements WithdrawalService {

    @Resource
    ExchangeRate exchangeRate;
    @Resource
    private BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BankInfoService bankInfoService;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;
    @Resource
    private BrazilVirtualPayConfigInfoMapper brazilVirtualPayConfigInfoMapper;
    ;
    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;
    @Resource
    private BrazilCurrencyInfoMapper brazilCurrencyInfoMapper;
    @Resource
    private TransactionMapper transactionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionOutDto subWithdrawal(WithdrawalInDto dto) {
        BrazilPlayerInfo player = brazilPlayerInfoMapper.queryByVcustId(ThreadLocalUserData.getUser().getVCustId());
        if (player == null) {
            throw new NoLoginException("玩家信息异常");
        }
        //提现金额校验
        if (BigDecimal.ZERO.compareTo(dto.getWithdrawalAmount()) > -1) {
            throw new ServiceException("提现金额需要大于0");
        }
        //校验安全密码
//        if(StringUtils.isNotEmpty(dto.getPayPassword())){
//            if(StringUtils.isEmpty(playerInfo.getSecurityCode())){
//                throw new GameOcBussinessException(PayErrorCode.ERROR1216);
//            }
//            if(!dto.getPayPassword().equals(playerInfo.getSecurityCode())){
//                throw new GameOcBussinessException(PayErrorCode.ERROR1215);
//            }
//        }
        BrazilPlayerWalletInfo playerWallet = brazilPlayerWalletInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerWalletInfo>()
                        .eq(BrazilPlayerWalletInfo::getPlayerId, player.getId())
                        .last("FOR UPDATE")
        );
        if (playerWallet == null) {
            throw new ServiceException("Player wallet data acquisition is abnormal");
        }
        // 余额不足
        if (playerWallet.getMoney().compareTo(dto.getWithdrawalAmount()) < 0) {
            throw new ServiceException("Insufficient balance");
        }
        // 校验提现时间是否允许
        BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(player.getAgentId(), dto.getWithdrawalType());
        LocalTime now = LocalTime.now();
        DateTimeFormatter localTimeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
        if (limitInfo.getWithdrawStartTime() != null) {
            LocalTime start = LocalTime.parse(limitInfo.getWithdrawStartTime(), localTimeFormat);
            if (start.isAfter(now)) {
                throw new ServiceException("The withdraw time is after" + limitInfo.getWithdrawStartTime() + " !");
            }
        }
        if (limitInfo.getWithdrawEndTime() != null) {
            LocalTime end = LocalTime.parse(limitInfo.getWithdrawEndTime(), localTimeFormat);
            if (end.isBefore(now)) {
                throw new ServiceException("The withdraw time is before" + limitInfo.getWithdrawEndTime() + " !");
            }
        }
        // 限额判断
        if (limitInfo.getWithdrawMin().compareTo(dto.getWithdrawalAmount()) > 0) {
            throw new ServiceException("The recharge amount must be greater than " + limitInfo.getWithdrawMin() + " !");
        }
        if (limitInfo.getWithdrawMax().compareTo(dto.getWithdrawalAmount()) < 0) {
            throw new ServiceException("The recharge amount must be less than " + limitInfo.getWithdrawMax() + " !");
        }


        // 操作之前余额 实际金额+彩金余额
        BigDecimal beforeMoney = playerWallet.getMoney().add(playerWallet.getRewardMoney());
        playerWallet.setMoney(playerWallet.getMoney().subtract(dto.getWithdrawalAmount()));
        // 更新钱包数据-下分
        brazilPlayerWalletInfoMapper.updateById(playerWallet);
        // 操作后金额
        BigDecimal afterMoney = playerWallet.getMoney().add(playerWallet.getRewardMoney());

        //创建金币日志
        BrazilCoinChangeLog logEntity = new BrazilCoinChangeLog();
        logEntity.setPlayerId(player.getId());
        logEntity.setAgentId(ThreadLocalUserData.getAgent().getId());
        logEntity.setBalanceBefore(beforeMoney);
        logEntity.setOperateAmount(dto.getWithdrawalAmount());
        logEntity.setBalanceAfter(afterMoney);
        logEntity.setOperateType(BaseConstants.WALLET_LOG_OPERATE_WITHDRAW);
        logEntity.setOperator(player.getAccountId());
        logEntity.setOperateTime(new Date());
        logEntity.setOperateDate(logEntity.getOperateTime());
        TransactionOutDto bankWithdrawalOrder;
        // 判断创建银行卡提现订单还是虚拟钱包提现订单
        if (dto.getWithdrawalType() == 1) {
            logEntity.setOperateSource("Player Withdraw");
            bankWithdrawalOrder = createBankWithdrawalOrder(dto, player, afterMoney);
        } else {
            logEntity.setOperateSource("Player Withdraw USDT");
            bankWithdrawalOrder = createVirtualWithdrawalOrder(dto, player, afterMoney);
        }

        brazilCoinChangeLogMapper.insert(logEntity);
        return bankWithdrawalOrder;
    }

    private TransactionOutDto createBankWithdrawalOrder(WithdrawalInDto dto, BrazilPlayerInfo player, BigDecimal afterMoney) {
        Date reqDate = new Date();
        //获取校验玩家的银行卡信息
        BrazilPlayerAttachBankInfo playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId, player.getId())
                        .eq(BrazilPlayerAttachBankInfo::getId, dto.getPayId())
        );
        if (playerAttachBankInfo == null) {
            throw new ServiceException("Your bank card information is wrong");
        }
        // 校验对应提现银行是否可用
        if (!bankInfoService.queryDepositBankAvailable(player.getAgentId(), playerAttachBankInfo.getBankName())) {
            throw new ServiceException("Bank is unavailable!");
        }
        // 生成订单信息
        BrazilTranscationLogInfo log = new BrazilTranscationLogInfo();
        log.setPlayerId(player.getId());
        log.setPlayerAccount(player.getCustId());
        log.setAgentId(player.getAgentId());
        log.setOperateAmount(dto.getWithdrawalAmount());
        log.setOperatorTime(reqDate);
        log.setOrderType(BaseConstants.DW_COMMON_WITHDRAW);
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        // 玩家银行信息
        log.setTargetSourceBank(playerAttachBankInfo.getBankName());
        log.setTargetSourceBankAccountName(playerAttachBankInfo.getRealName());
        log.setTargetSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        //设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        log.setTransactionId(txid);
        log.setProcessGroupIdx(player.getPlayerGroup());
        brazilTranscationLogInfoMapper.insert(log);
        TransactionOutDto withdrawal = new TransactionOutDto();
        withdrawal.setOrderCode(txid);
        withdrawal.setOperateAmount(dto.getWithdrawalAmount());
        withdrawal.setOrderTime(reqDate.getTime());
        withdrawal.setTargetSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        withdrawal.setTargetSourceBank(playerAttachBankInfo.getBankName());
        withdrawal.setTargetSourceBankAccountName(playerAttachBankInfo.getRealName());
        withdrawal.setOperateAmount(dto.getWithdrawalAmount());
        withdrawal.setLessMoney(afterMoney);
        return withdrawal;
    }

    private TransactionOutDto createVirtualWithdrawalOrder(WithdrawalInDto dto, BrazilPlayerInfo player, BigDecimal afterMoney) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        Date reqDate = new Date();
        BrazilPlayerAttachVirtualInfo brazilPlayerAttachVirtualInfo = brazilPlayerAttachVirtualInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getId, dto.getPayId())
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, player.getId()));
        if (brazilPlayerAttachVirtualInfo == null) {
            throw new ServiceException("Your Virtual Address information is wrong");
        }
        BrazilVirtualExchangeLogInfo brazilVirtualExchangeLogInfo = new BrazilVirtualExchangeLogInfo();
        brazilVirtualExchangeLogInfo.setAgentId(agent.getId());
        brazilVirtualExchangeLogInfo.setPlayerId(player.getId());
        brazilVirtualExchangeLogInfo.setPlayerAccount(player.getCustId());
        brazilVirtualExchangeLogInfo.setOrderType(BaseConstants.DW_COMMON_WITHDRAW);
        brazilVirtualExchangeLogInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        brazilVirtualExchangeLogInfo.setOperatorTime(reqDate);

        BrazilVirtualPayConfigInfo brazilVirtualPayConfigInfo = brazilVirtualPayConfigInfoMapper.selectOne(new LambdaQueryWrapper<BrazilVirtualPayConfigInfo>()
                .eq(BrazilVirtualPayConfigInfo::getAgentId, agent.getId())
                // 2 为提款
                .eq(BrazilVirtualPayConfigInfo::getVirtualExchangeGroupType, 2));

        if (brazilVirtualPayConfigInfo == null) {
            throw new ServiceException("Virtual Pay Config Unset!");
        }
        CurrencyInfo currencyInfo = brazilCurrencyInfoMapper.selectById(agent.getCurrency());
        brazilVirtualExchangeLogInfo.setCurrencyOut("USDT");
        // 判断配置的是实际汇率（用户自定义）2 还是 实时汇率 1
        if (brazilVirtualPayConfigInfo.getVirtualExchangeType() == 1) {
            GetExchangeRateDto target = exchangeRate.getExchangeRate(currencyInfo.getCurrencyCode(), "USDT");
            brazilVirtualExchangeLogInfo.setExchangeRate(target.getExchangeRate());
        } else {
            brazilVirtualExchangeLogInfo.setExchangeRate(brazilVirtualPayConfigInfo.getVirtualExchangeRealRate());
        }
        // 设置玩家到账地址
        brazilVirtualExchangeLogInfo.setTargetSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());
        // 设置手续费
        brazilVirtualExchangeLogInfo.setExchangeFee(dto.getWithdrawalAmount().multiply(brazilVirtualPayConfigInfo.getVirtualExchangeFeeRate()
                .divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY)));
        // 真实给玩家的 = 真实金额 - 手续费
        brazilVirtualExchangeLogInfo.setOperateAmount(dto.getWithdrawalAmount().subtract(brazilVirtualExchangeLogInfo.getExchangeFee()));
        // 真实给玩家的 * 汇率计算虚拟货币
        BigDecimal multiply = brazilVirtualExchangeLogInfo.getOperateAmount().multiply(brazilVirtualExchangeLogInfo.getExchangeRate());
        // 真实给玩家的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply.setScale(6, RoundingMode.CEILING));
        //设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfo.setProcessGroupIdx(player.getPlayerGroup());
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);
        TransactionOutDto withdrawal = new TransactionOutDto();
        withdrawal.setOrderCode(txid);
        withdrawal.setOperateAmount(dto.getWithdrawalAmount());
        withdrawal.setOrderTime(reqDate.getTime());
        withdrawal.setVirtualAddress(brazilPlayerAttachVirtualInfo.getAddress());
        withdrawal.setCurrencyCode(brazilVirtualExchangeLogInfo.getCurrencyIn());
        // 玩家到账虚拟金额
        withdrawal.setArrivedVirtualAmounts(brazilVirtualExchangeLogInfo.getOperateRealAmount());
        withdrawal.setLessMoney(afterMoney);
        return withdrawal;
    }

    @Override
    public List<TransactionOutDto> getWithdrawalOrderHistory(Integer payType, Integer page, Integer pageSize) {
        return transactionMapper.getTransactionOrderHistory(ThreadLocalUserData.getUser().getPlayerId(),
                payType, (page - 1) * pageSize, pageSize, 2);
    }

}
