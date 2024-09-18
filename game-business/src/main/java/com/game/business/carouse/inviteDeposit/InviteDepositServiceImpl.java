package com.game.business.carouse.inviteDeposit;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.game.business.carouse.dto.out.InviteDepositOutDto;
import com.game.business.carouse.dto.out.InviteDepositRewardDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.carouse.redMoney.dto.ReqMoneyQueryOutDto;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.IpUtils;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.depositAgent.DepositAgentRewardBaseDto;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.inviteDeposit.InviteDepositRewardParam;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.redMoney.RedMoneyParamDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilGameCarouseInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class InviteDepositServiceImpl implements InviteDepositService{

    @Autowired
    private BrazilGameCarouseInfoMapper brazilGameCarouseInfoMapper;

    @Autowired
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    public InviteDepositOutDto queryInviteDepositDetail(HttpServletRequest httpServletRequest) {
        InviteDepositOutDto dto=new InviteDepositOutDto();
        Date opDate = new Date();
        BrazilGameCarouseInfo carouseInfo = brazilGameCarouseInfoMapper.queryInviteNumCarouse(BaseConstants.CAROUSE_TYPE_INVITE_DEPOSIT, ThreadLocalUserData.getAgent().getId());
        if (carouseInfo == null) {
            return dto;
        }
        if (carouseInfo.getTimeLimitType() == 2) {//限制时间类型
            //判断是否限制时间
            if (!(carouseInfo.getTimeLimitStartDate() != null && carouseInfo.getTimeLimitEndDate() != null &&
                    opDate.compareTo(carouseInfo.getTimeLimitStartDate()) > 0 && opDate.compareTo(carouseInfo.getTimeLimitEndDate()) < 0)) {
                return dto;
            }
        }
        //活动配置参数
        InviteDepositRewardParam param=null;
        if (StringUtils.isNotBlank(carouseInfo.getParams())) {
            List<JSONObject> list = JSONArray.parseArray(carouseInfo.getParams(), JSONObject.class);
            if (!list.isEmpty()) {
                //获取配置
                JSONObject jsonObject = list.get(0);
                param = jsonObject.toJavaObject(InviteDepositRewardParam.class);
            }
        }
        if(param==null){
            return dto;
        }
        dto.setCarouseId(carouseInfo.getId());
        dto.setParam(param);
        dto.setBetAmountLimit(param.getBetAmountLimit());
        dto.setAccumulatedAmount(param.getAccumulatedAmount());
        dto.setRewardMoneyRate(param.getRewardMoneyRate());
        dto.setAccumulatedAmount(param.getAccumulatedAmount());
        try {
            PlayerRedisEntity player=ThreadLocalUserData.getUser();
            //判断操作类型
            if(param.getOperateType()==1){//指定玩家角色
                Integer playerRole=param.getPlayerRole();
                if(playerRole==null || !player.getPlayerInfo().getPlayerRole().equals(playerRole)){
                    return dto;
                }
            }else if(param.getOperateType()==2){//指定玩家id集合
                if(StringUtils.isBlank(param.getPlayerIds())){
                    return dto;
                }
                String ids=param.getPlayerIds().replaceAll("，",",");
                List<String> idList= Arrays.asList(ids.split(","));
                if(idList==null||idList.size()==0||!idList.contains(player.getPlayerId().toString())){
                    return dto;
                }
            }
            BigDecimal accumulatedAmount=BigDecimal.ZERO;
            if(param.getAccumulatedAmount()!=null){
                accumulatedAmount=param.getAccumulatedAmount();
            }
            Long playerId=ThreadLocalUserData.getUser().getPlayerId();
            BigDecimal totalDepoitAmount = gameCarouseInfoMapper.queryInvitePlayerTotalDeposit(playerId,accumulatedAmount);
            InviteDepositRewardDto rewardDto = gameCarouseInfoMapper.queryTotalRewardAmountByCarouse(BaseConstants.CAROUSE_TYPE_INVITE_DEPOSIT,playerId);
            //计算可领取的奖励金额
            if(totalDepoitAmount.compareTo(BigDecimal.ZERO) > 0 && param.getRewardMoneyRate().compareTo(BigDecimal.ZERO) > 0){
                //累充-已领取的充值金额
                BigDecimal depositAmount=totalDepoitAmount.subtract(rewardDto.getReceiveDepositAmount());
                dto.setDepositAmount(depositAmount);
                if(depositAmount.compareTo(BigDecimal.ZERO) > 0){
                    BigDecimal rewardAmount=depositAmount.multiply(param.getRewardMoneyRate().divide(new BigDecimal(100),2,BigDecimal.ROUND_HALF_DOWN));
                    dto.setRewardAmount(rewardAmount);
                }
            }
            dto.setTotalDepoitAmount(totalDepoitAmount);
            dto.setReceivedRewardAmount(rewardDto.getReceivedRewardAmount());
            return dto;
        }catch (ServiceBaseException e){
            if(!e.getErrorId().equals(ServiceErrorCode.ERROR4013.toString())){
                log.error(e.getMessage(),e);
            }
            return dto;
        }catch (Exception e){
            log.error(e.getMessage(),e);
            return dto;
        }
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal getReward(HttpServletRequest request) throws ParseException {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:InviteDeposit:" + player.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        BigDecimal rewardMoney=BigDecimal.ZERO;
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            //获取活动列表
            InviteDepositOutDto outDto=queryInviteDepositDetail(request);
            if(outDto==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
            }
            InviteDepositRewardParam param=outDto.getParam();
            //判断操作类型
            if(param.getOperateType()==1){//指定玩家角色
                Integer playerRole=param.getPlayerRole();
                if(playerRole==null || !player.getPlayerInfo().getPlayerRole().equals(playerRole)){
                    return BigDecimal.ZERO;
                }
            }else if(param.getOperateType()==2){//指定玩家id集合
                if(StringUtils.isBlank(param.getPlayerIds())){
                    return BigDecimal.ZERO;
                }
                String ids=param.getPlayerIds().replaceAll("，",",");
                List<String> idList= Arrays.asList(ids.split(","));
                if(idList==null||idList.size()==0||!idList.contains(player.getPlayerId().toString())){
                    return BigDecimal.ZERO;
                }
            }
            //获取奖励金额
            rewardMoney=outDto.getRewardAmount();
            if(rewardMoney.compareTo(BigDecimal.ZERO)!=1){
                return BigDecimal.ZERO;
            }
            //操作玩家余额
            OpPlayerBalanceInDto dto=new OpPlayerBalanceInDto();
            //设置订单id
            String txId = MD5Util.MD5Encode(player.getPlayerId() + ":" + System.currentTimeMillis(), "utf8");
            dto.setTransactionId(txId);
            dto.setPlayerId(player.getPlayerId());
            dto.setAgentId(player.getAgentId());
            dto.setOpAmount(rewardMoney);
            dto.setOperateType(BaseConstants.WALLET_LOG_CAROUSE_TYPE_INVITE_DEPOSIT);
            dto.setOperateSource("INVITE DEPOSIT REWARD");
            dto.setOperator("SYSTEM");
            dto.setCarouseId(outDto.getCarouseId());
            dto.setClickIp(IpUtils.getIpAddr(request));
            dto.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
            dto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE_DEPOSIT);
            BigDecimal depositAmount=outDto.getDepositAmount();
            dto.setDepositAmount(depositAmount);
            brazilPlayerWalletInfoService.opPlayerBalance(dto);
            //判断打码
            if(outDto.getBetAmountLimit().compareTo(BigDecimal.ZERO)==1){
                verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                        player.getAgentId(),
                        player.getPlayerId(),
                        rewardMoney,
                        BigDecimal.ZERO,
                        outDto.getBetAmountLimit(),
                        BaseConstants.CAROUSE_TYPE_RED_MONEY_REWARD,
                        false
                );
            }
        }catch (Exception e){
            log.error(e.getMessage(), e);
            throw new ServiceException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }

        return rewardMoney;
    }


}
