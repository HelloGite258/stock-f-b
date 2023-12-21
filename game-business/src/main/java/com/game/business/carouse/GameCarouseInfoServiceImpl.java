package com.game.business.carouse;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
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
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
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

    @Override
    @Cacheable(value = CacheConstant.API_WEB_CAROUSE_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<GameCarouseInfoOutDto> gameCarouseInfoList(Long agentId) {
        List<GameCarouseInfoOutDto> gameCarouseInfoOutDtoList = gameCarouseInfoMapper.gameCarouseInfoList(agentId);
        return gameCarouseInfoOutDtoList;
    }

    @Override
    @Async
    @Transactional(rollbackFor = Exception.class)
    public void registerReward(Long agentId,BrazilPlayerWalletInfo brazilPlayerWalletInfo) {
        BrazilGameCarouseInfo carouseInfo=gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId,agentId)
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_REGISTER_REWARD)
        );
        if(carouseInfo==null||!carouseInfo.getAvailable()){
            return;
        }
        if(StringUtils.isBlank(carouseInfo.getParams())){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1097);
        }
        JSONObject configJson=JSONObject.parseObject(carouseInfo.getParams());
        BigDecimal rewardAmount=configJson.getBigDecimal("rewardAmount");//奖励金额
        BigDecimal withdrawLimitOdd=configJson.getBigDecimal("withdrawLimitOdd");//打码
        //增加余额
        if(rewardAmount.compareTo(BigDecimal.ZERO)==1){
            //增加余额
            OpPlayerBalanceInDto dto=new OpPlayerBalanceInDto();//设置订单id
            String txid = MD5Util.MD5Encode(brazilPlayerWalletInfo.getPlayerId() + ":" + new Date().getTime(), "utf8");
            dto.setTransactionId(txid);
            dto.setPlayerId(brazilPlayerWalletInfo.getPlayerId());
            dto.setAgentId(agentId);
            dto.setOpAmount(rewardAmount);
            dto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_TYPE_REGISTER_REWARD);
            dto.setOperateSource("Register reward");
            dto.setOperator("Register reward");
            dto.setCarouseId(carouseInfo.getId());
            dto.setCarouseType(BaseConstants.CAROUSE_TYPE_REGISTER_REWARD);
            dto.setClickIp(ThreadLocalUserData.getUserIp());
            brazilPlayerWalletInfoService.opPlayerBalance(dto);
        }
        //添加打码任务
        if(withdrawLimitOdd.compareTo(BigDecimal.ZERO)==1){
            //增加打码
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    agentId,
                    brazilPlayerWalletInfo.getPlayerId(),
                    BigDecimal.ZERO,
                    rewardAmount,
                    BigDecimal.ZERO,
                    withdrawLimitOdd,
                    null,
                    false);
        }
    }

}
