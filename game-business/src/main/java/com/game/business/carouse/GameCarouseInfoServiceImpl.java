package com.game.business.carouse;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.MD5Util;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class GameCarouseInfoServiceImpl implements GameCarouseInfoService {

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;
    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;


    @Resource
    private BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Override
    @Cacheable(value = CacheConstant.API_WEB_CAROUSE_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId) {
        List<GameCarouseInfoOutDto> gameCarouseInfoOutDtoList = gameCarouseInfoMapper.gameCarouseInfoList(agentId);
        return gameCarouseInfoOutDtoList;
    }

    @Override
    @Async
    @Transactional(rollbackFor = Exception.class)
    public void registerReward(Long siteId,Long agentId,BrazilPlayerWalletInfo brazilPlayerWalletInfo,String ip) {
        BrazilGameCarouseInfo carouseInfo=gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId,siteId)
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_REGISTER_REWARD)
        );
        if(carouseInfo==null||!carouseInfo.getAvailable()){
            return;
        }
        if(StringUtils.isBlank(carouseInfo.getParams())){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1097);
        }
        JSONObject configJson= JSONArray.parseArray(carouseInfo.getParams(),JSONObject.class).get(0);
        BigDecimal rewardAmount=configJson.getBigDecimal("rewardAmount");//奖励金额
        BigDecimal withdrawLimitOdd=configJson.getBigDecimal("withdrawLimitOdd");//打码
        String txid = MD5Util.MD5Encode(brazilPlayerWalletInfo.getPlayerId() + ":" + new Date().getTime(), "utf8");
        //查询同ip下是否已领取过
        Integer clickNumByIp = brazilWelfareDeliveryLogsMapper.queryClickNumByCarouseOfIpAllDate(BaseConstants.CAROUSE_TYPE_REGISTER_REWARD, ip, brazilPlayerWalletInfo.getPlayerId(), agentId);
        if(clickNumByIp>0){
            BrazilWelfareDeliveryLogsEntity deliveryLog=new BrazilWelfareDeliveryLogsEntity();
            deliveryLog.setPlayerId(brazilPlayerWalletInfo.getPlayerId());
            deliveryLog.setAgentId(agentId);
            deliveryLog.setWelfareType(BaseConstants.CAROUSE_TYPE_REGISTER_REWARD);
            deliveryLog.setOperateAmount(rewardAmount);
            deliveryLog.setStatisticalDate(LocalDate.now());
            deliveryLog.setStatisticalTime(LocalDateTime.now());
            deliveryLog.setClickTime(LocalDateTime.now());
            deliveryLog.setStatus(2);
            deliveryLog.setTxid(txid);
            deliveryLog.setRewardLevel(null);
            deliveryLog.setClickIp(ip);
            brazilWelfareDeliveryLogsMapper.insert(deliveryLog);
            return;
        }
        //增加余额
        if(rewardAmount.compareTo(BigDecimal.ZERO)==1){
            //增加余额
            OpPlayerBalanceInDto dto=new OpPlayerBalanceInDto();//设置订单id
            dto.setTransactionId(txid);
            dto.setPlayerId(brazilPlayerWalletInfo.getPlayerId());
            dto.setAgentId(agentId);
            dto.setOpAmount(rewardAmount);
            dto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_TYPE_REGISTER_REWARD);
            dto.setOperateSource("注册赠送彩金");
            dto.setOperator("注册赠送彩金");
            dto.setCarouseId(carouseInfo.getId());
            dto.setCarouseType(BaseConstants.CAROUSE_TYPE_REGISTER_REWARD);
            dto.setClickIp(ip);
            brazilPlayerWalletInfoService.opPlayerBalance(dto);
        }
        //添加打码任务
        if(withdrawLimitOdd.compareTo(BigDecimal.ZERO)==1){
            //BigDecimal operateAmount = rewardAmount.multiply(withdrawLimitOdd);
            //增加打码
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    agentId,
                    brazilPlayerWalletInfo.getPlayerId(),
                    BigDecimal.ZERO,
                    rewardAmount,
                    BigDecimal.ZERO,
                    withdrawLimitOdd,
                    BaseConstants.CAROUSE_TYPE_REGISTER_REWARD,
                    false);
        }
    }

}
