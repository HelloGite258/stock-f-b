package com.game.business.deposit;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.deposit.dto.DepositInDto;
import com.game.business.deposit.dto.DepositOutDto;
import com.game.business.player.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import com.game.utils.MD5Util;
import com.game.utils.PlayerLoginUtils;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.constants.BaseConstants;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilTranscationLogInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class DepositServiceImpl implements DepositService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    private BankInfoService bankInfoService;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DepositOutDto submitDeposit(DepositInDto dto) {
        Date reqDate = new Date();
        //获取玩家信息
        BrazilPlayerInfo player = brazilPlayerInfoMapper.queryByVcustId(ThreadLocalUserData.getUser().getVCustId());
        PlayerLoginUtils.verifyPlayerStatus(player);
        BigDecimal depositAmount = dto.getDepositAmount();
        Boolean isLock = false;
        //缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:DEPOSIT:" + player.getId();
        String taskExecuteCacheVal = "Locking...";
        try {
            //redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceException("Processing, please wait！");
            }
            //获取校验玩家的银行卡信息
            BrazilPlayerAttachBankInfo playerAttachBankInfo = bankInfoService.queryPlayerAttachBankInfo(player.getId(), dto.getBankCode(), dto.getBankName());
            if (playerAttachBankInfo == null) {
                throw new ServiceException("Your bank card information is wrong");
            }
            //校验充值金额必须大于0
            if (depositAmount.compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceException("Invalid recharge amount!");
            }
            //校验对应充值银行是否可用
            if (!bankInfoService.queryDepositBankAvailable(player.getAgentId(), dto.getBankName())) {
                throw new ServiceException("Bank is unavailable!");
            }
            //限额判断
            BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(player.getAgentId());
            if (limitInfo.getDepositMin().compareTo(depositAmount) > 0) {
                throw new ServiceException("The recharge amount must be greater than " + limitInfo.getDepositMin() + " !");
            }
            if (limitInfo.getDepositMax().compareTo(depositAmount) < 0) {
                throw new ServiceException("The recharge amount must be less than " + limitInfo.getDepositMin() + " !");
            }
            //根据玩家分组随机获取对应的卡池
            QueryDepositBankInfoInDto depositBankInfoInDto = new QueryDepositBankInfoInDto();
            depositBankInfoInDto.setAgentId(player.getAgentId());
            depositBankInfoInDto.setBankName(dto.getBankName());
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
            log.setOperateAmount(depositAmount);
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
            DepositOutDto outDto = new DepositOutDto();
            outDto.setOrderCode(txid);
            outDto.setDepositAmount(depositAmount);
            outDto.setOrderTime(reqDate.getTime());
            outDto.setTargetSourceBank(brazilPayBankListInfo.getBankType());
            outDto.setTargetSourceBankAccountName(brazilPayBankListInfo.getRealName());
            outDto.setTargetSourceBankAccountNum(brazilPayBankListInfo.getBankCode());
            outDto.setStatus(log.getOperateStatus());
            return outDto;
        } catch (ServiceException e) {
            throw new ServiceException(e.getMessage());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException("System error!");
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }

    }

    @Override
    public List<DepositOutDto> getDepositOrderHistory(Integer page, Integer pageSize) {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        List<BrazilTranscationLogInfo> brazilTransactionLogInfos = brazilTranscationLogInfoMapper.selectList(new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                .eq(BrazilTranscationLogInfo::getPlayerId, user.getPlayerId())
                .eq(BrazilTranscationLogInfo::getOrderType, BaseConstants.DW_COMMON_DEPOSIT)
                .orderByDesc(BrazilTranscationLogInfo::getOperateTime).last("LIMIT " + ((page - 1) * pageSize) + "," + pageSize));
        return new ArrayList<DepositOutDto>() {{
            brazilTransactionLogInfos.forEach(x -> {
                DepositOutDto outDto = new DepositOutDto();
                outDto.setOrderCode(x.getTransactionId());
                outDto.setDepositAmount(x.getOperateAmount());
                outDto.setOrderTime(x.getOperateTime().getTime());
                outDto.setTargetSourceBank(x.getTargetSourceBank());
                outDto.setTargetSourceBankAccountName(x.getTargetSourceBankAccountName());
                outDto.setTargetSourceBankAccountNum(x.getTargetSourceBankAccountNum());
                outDto.setStatus(x.getOperateStatus());
                add(outDto);
            });
        }};
    }

}
