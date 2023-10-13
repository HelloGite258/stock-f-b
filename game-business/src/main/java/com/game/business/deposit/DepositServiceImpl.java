package com.game.business.deposit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.deposit.dto.DepositInDto;
import com.game.business.transaction.dto.TransactionOutDto;
import com.game.business.transaction.mapper.TransactionMapper;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import com.game.utils.ExchangeRate;
import com.game.utils.MD5Util;
import com.game.utils.PlayerLoginUtils;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.constants.BaseConstants;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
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
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class DepositServiceImpl implements DepositService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    ExchangeRate exchangeRate;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;
    @Resource
    private BankInfoService bankInfoService;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;
    @Resource
    private BrazilVirtualPayInfoMapper brazilVirtualPayInfoMapper;
    @Resource
    private BrazilCurrencyInfoMapper brazilCurrencyInfoMapper;
    @Resource
    private BrazilVirtualPayConfigInfoMapper brazilVirtualPayConfigInfoMapper;
    @Resource
    TransactionMapper transactionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionOutDto submitDeposit(DepositInDto dto) {
        // 获取玩家信息
        BrazilPlayerInfo player = brazilPlayerInfoMapper.queryByVcustId(ThreadLocalUserData.getUser().getVCustId());
        PlayerLoginUtils.verifyPlayerStatus(player);
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:DEPOSIT:" + player.getId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceException("Processing, please wait！");
            }
            // 校验充值金额必须大于0
            if (dto.getDepositAmount().compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceException("Invalid recharge amount!");
            }
            // 限额判断
            BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(player.getAgentId(), dto.getPaymentType());
            if (limitInfo.getDepositMin().compareTo(dto.getDepositAmount()) > 0) {
                throw new ServiceException("The recharge amount must be greater than " + limitInfo.getDepositMin() + " !");
            }
            if (limitInfo.getDepositMax().compareTo(dto.getDepositAmount()) < 0) {
                throw new ServiceException("The recharge amount must be less than " + limitInfo.getDepositMax() + " !");
            }
            if (dto.getPaymentType() == 1) {
                return createBankOrder(dto, player);
            } else {
                return createVirtualCurrencyOrder(dto, player);
            }
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    private TransactionOutDto createBankOrder(DepositInDto dto, BrazilPlayerInfo player) {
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
        //校验对应充值银行是否可用
        if (!bankInfoService.queryDepositBankAvailable(player.getAgentId(), playerAttachBankInfo.getBankName())) {
            throw new ServiceException("Bank is unavailable!");
        }
        //根据玩家分组随机获取对应的卡池
        QueryDepositBankInfoInDto depositBankInfoInDto = new QueryDepositBankInfoInDto();
        depositBankInfoInDto.setAgentId(player.getAgentId());
        depositBankInfoInDto.setBankName(playerAttachBankInfo.getBankName());
        depositBankInfoInDto.setPlayerGroup(player.getPlayerGroup());
        BrazilPayBankListInfo brazilPayBankListInfo = bankInfoService.queryDepositBankInfo(depositBankInfoInDto);
        if (brazilPayBankListInfo == null) {
            //暂无可用银行卡
            throw new ServiceException("No bank cards available yet!");
        }
        //生成订单信息
        BrazilTranscationLogInfo log = new BrazilTranscationLogInfo();
        log.setPlayerId(player.getId());
        log.setPlayerAccount(player.getCustId());
        log.setAgentId(player.getAgentId());
        log.setOperateAmount(dto.getDepositAmount());
        log.setOperatorTime(reqDate);
        log.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        //玩家银行信息
        log.setOperateSourceBank(playerAttachBankInfo.getBankName());
        log.setOperateSourceBankAccountName(playerAttachBankInfo.getRealName());
        log.setOperateSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        //代理银行信息
        log.setTargetSourceBank(brazilPayBankListInfo.getBankType());
        log.setTargetSourceBankAccountName(brazilPayBankListInfo.getRealName());
        log.setTargetSourceBankAccountNum(brazilPayBankListInfo.getBankCode());
        //设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        log.setTransactionId(txid);
        log.setProcessGroupIdx(player.getPlayerGroup());
        brazilTranscationLogInfoMapper.insert(log);
        //返回dto
        TransactionOutDto outDto = new TransactionOutDto();
        outDto.setOrderCode(txid);
        outDto.setOperateAmount(dto.getDepositAmount());
        outDto.setOrderTime(reqDate.getTime());

        outDto.setOperateSourceBank(playerAttachBankInfo.getBankName());
        outDto.setOperateSourceBankAccountName(playerAttachBankInfo.getRealName());
        outDto.setOperateSourceBankAccountNum(playerAttachBankInfo.getBankCode());

        outDto.setTargetSourceBank(brazilPayBankListInfo.getBankName());
        outDto.setTargetSourceBankAccountName(brazilPayBankListInfo.getRealName());
        outDto.setTargetSourceBankAccountNum(brazilPayBankListInfo.getBankCode());

        outDto.setStatus(log.getOperateStatus());
        return outDto;
    }


    private TransactionOutDto createVirtualCurrencyOrder(DepositInDto dto, BrazilPlayerInfo player) {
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
        brazilVirtualExchangeLogInfo.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        brazilVirtualExchangeLogInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        brazilVirtualExchangeLogInfo.setOperatorTime(reqDate);

        BrazilVirtualPayConfigInfo brazilVirtualPayConfigInfo = brazilVirtualPayConfigInfoMapper.selectOne(new LambdaQueryWrapper<BrazilVirtualPayConfigInfo>()
                .eq(BrazilVirtualPayConfigInfo::getAgentId, agent.getId())
                // 1 为充值
                .eq(BrazilVirtualPayConfigInfo::getVirtualExchangeGroupType, 1));

        if (brazilVirtualPayConfigInfo == null) {
            throw new ServiceException("Virtual Pay Config Unset!");
        }
        CurrencyInfo currencyInfo = brazilCurrencyInfoMapper.selectById(agent.getCurrency());
        brazilVirtualExchangeLogInfo.setCurrencyIn("USDT");
        brazilVirtualExchangeLogInfo.setCurrencyOut(currencyInfo.getCurrencyCode());
        // 判断配置的是实际汇率（用户自定义）2 还是 实时汇率 1
        if (brazilVirtualPayConfigInfo.getVirtualExchangeType() == 1) {
            GetExchangeRateDto target = exchangeRate.getExchangeRate(currencyInfo.getCurrencyCode(), "USDT");
            brazilVirtualExchangeLogInfo.setExchangeRate(target.getExchangeRate());
        } else {
            brazilVirtualExchangeLogInfo.setExchangeRate(brazilVirtualPayConfigInfo.getVirtualExchangeRealRate());
        }
        brazilVirtualExchangeLogInfo.setOperateSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());
        // 设置手续费
        brazilVirtualExchangeLogInfo.setExchangeFee(dto.getDepositAmount().multiply(brazilVirtualPayConfigInfo.getVirtualExchangeFeeRate().divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY)));
        // 真实金额 - 手续费
        brazilVirtualExchangeLogInfo.setOperateAmount(dto.getDepositAmount().subtract(brazilVirtualExchangeLogInfo.getExchangeFee()));
        BigDecimal multiply = dto.getDepositAmount().multiply(brazilVirtualExchangeLogInfo.getExchangeRate());
        // 需要充值的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply.setScale(6, RoundingMode.CEILING));
        //设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);
        QueryDepositBankInfoInDto depositBankInfoInDto = new QueryDepositBankInfoInDto();
        depositBankInfoInDto.setAgentId(player.getAgentId());
        depositBankInfoInDto.setPlayerGroup(player.getPlayerGroup());
        // 随机一个虚拟货币地址
        BrazilVirtualPayInfo randomOne = brazilVirtualPayInfoMapper.getRandomOne(player.getPlayerGroup(), agent.getId());
        if (randomOne == null) {
            // 暂无可用虚拟货币地址
            throw new ServiceException("No Address available yet!");
        }
        // 返回dto
        TransactionOutDto outDto = new TransactionOutDto();
        outDto.setOrderCode(txid);
        outDto.setOperateAmount(dto.getDepositAmount());
        outDto.setOrderTime(reqDate.getTime());
        outDto.setVirtualAmount(brazilVirtualExchangeLogInfo.getOperateRealAmount());
        outDto.setOperateVirtualAddress(brazilPlayerAttachVirtualInfo.getAddress());
        outDto.setVirtualAddress(randomOne.getVirtualAddress());
        outDto.setVirtualImg(randomOne.getVirtualImg());
        outDto.setStatus(brazilVirtualExchangeLogInfo.getOperateStatus());
        outDto.setCurrencyCode(brazilVirtualExchangeLogInfo.getCurrencyIn());
        outDto.setOrderType(dto.getPaymentType());
        return outDto;
    }

    @Override
    public List<TransactionOutDto> getDepositOrderHistory(Integer payType, Integer page, Integer pageSize) {
        return transactionMapper.getTransactionOrderHistory(ThreadLocalUserData.getUser().getPlayerId(),
                payType, (page - 1) * pageSize, pageSize, 1);
    }
}
