package com.game.brazil.lever;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.opPLayerLog.BrazilOperatePlayerLogInfoService;
import com.game.brazil.user.dto.LeverDto;
import com.game.brazil.user.dto.UserInfoDto;
import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.UserLeverVipDto;
import com.game.brazil.user.mapper.UserLeverMapper;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilOperatePlayerLogInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static com.YLZ.game.constants.WelfareConstants.WELFARE_TYPE_UPGRADE_REWARDS;

@Service
public class BaseUserLeverServiceImpl implements BaseUserLeverService {

    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;

    @Resource
    private UserLeverMapper userLeverMapper;

    @Resource
    BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;
    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    BrazilOperatePlayerLogInfoService brazilOperatePlayerLogInfoService;
    @Resource
    RedisUtil redisUtil;

    @Override
    public UserLeverDto getVipLever() {
        UserLeverDto playerLeverDto = new UserLeverDto();
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<BrazilPlayerVipInfo> vipInfo = brazilPlayerVipInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId()));
        Integer vipLever;
        if (player.getPlayerInfo().getStatus() != null) {
            vipLever = player.getPlayerInfo().getStatus() + 1;
        } else {
            vipLever = 1;
        }
        BigDecimal needBetTotal=BigDecimal.ZERO;
        BigDecimal needDepositTotal=BigDecimal.ZERO;
        for (BrazilPlayerVipInfo item : vipInfo) {
            LeverDto leverDto = new LeverDto();
            leverDto.setId(item.getId());
            leverDto.setVip_lever(item.getVipLevel());
            leverDto.setNeed_deposit(item.getLevelUpDepositAmount());
            leverDto.setNeed_game(item.getLevelUpBetAmount());
            leverDto.setDay_send(item.getDaylyAmount());
            leverDto.setWeek_send(item.getWeeklyAmount());
            leverDto.setMonth_send(item.getMonthlyAmount());
            leverDto.setUp_bouns(item.getRewardAmount());
            leverDto.setWithdraw_max(item.getWithdrawMaxAmountDay());
            leverDto.setLimit_num(item.getWithdrawNum());
            needBetTotal=needBetTotal.add(item.getLevelUpBetAmount());
            needDepositTotal=needDepositTotal.add(item.getLevelUpDepositAmount());
            if (item.getVipLevel()==vipLever) {
                playerLeverDto.setNext_lever(leverDto);
                playerLeverDto.setNeed_game(item.getLevelUpBetAmount());
                playerLeverDto.setNeed_deposit(item.getLevelUpDepositAmount());
                BigDecimal needGame=needBetTotal.subtract(player.getPlayerInfo().getBetSumValue());
                playerLeverDto.setNeed_game_next(needGame.compareTo(BigDecimal.ZERO)==-1?BigDecimal.ZERO:needGame);
                BigDecimal needDeposit=needDepositTotal.subtract(player.getPlayerInfo().getTotalin());
                playerLeverDto.setNeed_deposit_next(needDeposit.compareTo(BigDecimal.ZERO)==-1?BigDecimal.ZERO:needDeposit);
            }
            playerLeverDto.getLever_list().add(leverDto);
        }

        //获取7天的日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 获取今天的日期
        LocalDate today = LocalDate.now();
        String beginDate=today.format(formatter);
        String endDate=today.minusDays(7).format(formatter);
        playerLeverDto.setBouns(brazilWelfareDeliveryLogsMapper.queryTotalVipRewardAmount(
                player.getAgentId(), player.getPlayerId(), WELFARE_TYPE_UPGRADE_REWARDS,endDate,beginDate
                )
        );
        return playerLeverDto;

    }

    @Override
    public UserLeverVipDto getLever(Long userId) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<UserInfoDto> userInfoDtoList = userLeverMapper.getLever(player.getPlayerId());
        UserLeverVipDto userLeverVipDto = new UserLeverVipDto();
        userLeverVipDto.setHistory(userInfoDtoList);
        userInfoDtoList.forEach(info -> {
            if (info.getMoney() != null) {
                userLeverVipDto.setTotal(userLeverVipDto.getTotal().add(info.getMoney()));
            }
        });
        return userLeverVipDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getVipReward() {
        PlayerRedisEntity playerRedisEntity=ThreadLocalUserData.getUser();
        String taskExecuteCacheKey = "FB:PROCESS:VipReward:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        Boolean isLock=false;
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            //获取7天的日期
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            // 获取今天的日期
            LocalDate today = LocalDate.now();
            String beginDate=today.format(formatter);
            String endDate=today.minusDays(7).format(formatter);
            //获取所有vip奖励
            List<BrazilWelfareDeliveryLogsEntity> list=brazilWelfareDeliveryLogsMapper.selectList(
                    new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                            .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerRedisEntity.getPlayerId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, playerRedisEntity.getAgentId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getStatus, 0)
                            .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WELFARE_TYPE_UPGRADE_REWARDS)
                            .between(BrazilWelfareDeliveryLogsEntity::getStatisticalDate,endDate,beginDate)
                            .last(" for update ")
            );
            if(list!=null&&list.size()>0){
                //获取vip信息
                BrazilPlayerVipInfo vipInfo=brazilPlayerVipInfoMapper.selectOne(
                        new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                                .eq(BrazilPlayerVipInfo::getAgentId,ThreadLocalUserData.getAgent().getSiteId())
                                .eq(BrazilPlayerVipInfo::getVipLevel,playerRedisEntity.getPlayerInfo().getStatus())
                                .last("limit 1")
                );
                if(vipInfo==null){
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1112);
                }
                //遍历奖励列表
                list.forEach(item -> {
                    Integer walletLogType=null;
                    String redEnvelope = "";
                    String msg="";
                    switch (item.getRewardLevel()){
                        case 991:
                            walletLogType=BaseConstants.WALLET_LOG_VIP_DAY_REWARD;
                            redEnvelope = "daylyRedEnvelopes";
                            msg="每天奖励";
                            break;
                        case 992:
                            walletLogType=BaseConstants.WALLET_LOG_VIP_WEEK_REWARD;
                            redEnvelope = "WeeklyRedEnvelopes";
                            msg="每周奖励";
                            break;
                        case 993:
                            walletLogType=BaseConstants.WALLET_LOG_VIP_MONTH_REWARD;
                            redEnvelope = "MonthlyRedEnvelopes";
                            msg="每月奖励";
                            break;
                        default:
                            walletLogType=BaseConstants.WALLET_LOG_VIP_UPGRADE_BONUS;
                            redEnvelope = "vipLevelUpgradeBonus";
                            msg="vip"+item.getRewardLevel()+"升级奖励";
                            break;

                    }
                    //更新为已领取
                    item.setStatus(1);
                    item.setClickTime(LocalDateTime.now());
                    item.setClickIp(ThreadLocalUserData.getUserIp());
                    item.setOrderStatus(true);
                    //交易id
                    String txid=MD5Util.MD5Encode("vip" + System.currentTimeMillis() + redEnvelope + playerRedisEntity.getPlayerId() + item.getRewardLevel(),"utf-8").toUpperCase(Locale.ROOT);
                    item.setTxid(txid);
                    brazilWelfareDeliveryLogsMapper.updateById(item);
                    //发送奖励
                    OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                    opPlayerBalanceInDto.setAgentId(playerRedisEntity.getAgentId());
                    opPlayerBalanceInDto.setPlayerId(playerRedisEntity.getPlayerId());
                    opPlayerBalanceInDto.setOpAmount(item.getOperateAmount());
                    opPlayerBalanceInDto.setOperateType(walletLogType);
                    opPlayerBalanceInDto.setOperator("一键领取");
                    opPlayerBalanceInDto.setCarouseId(null);
                    opPlayerBalanceInDto.setOperateSource(msg);
                    opPlayerBalanceInDto.setRewardLevel(item.getRewardLevel());
                    opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                    opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_UPGRADE);
                    opPlayerBalanceInDto.setTransactionId(txid);
                    //金币 福利日志 修改余额
                    brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                    if (vipInfo.getRate().compareTo(BigDecimal.ZERO) > 0) {
                        //增加打码
                        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                                playerRedisEntity.getAgentId(),
                                playerRedisEntity.getPlayerId(),
                                BigDecimal.ZERO,
                                item.getOperateAmount(),
                                BigDecimal.ZERO,
                                vipInfo.getRate(),
                                BaseConstants.CAROUSE_TYPE_UPGRADE,
                                false);
                    }
                });

            }
        }catch (ServiceBaseException e){
            throw new ServiceBaseException(e.getMessage());
        }catch (Exception e){
            throw new ServiceBaseException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }


    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void vipLeverUp() {
        PlayerRedisEntity playerRedisEntity=ThreadLocalUserData.getUser();
        String taskExecuteCacheKey = "FB:PROCESS:VipLevelUp:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        Boolean isLock=false;
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            //获取所有vip
            List<BrazilPlayerVipInfo> vipInfo = brazilPlayerVipInfoMapper.selectList(
                    new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                            .eq(BrazilPlayerVipInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId()));
            BigDecimal needDepositTotal=BigDecimal.ZERO;
            BigDecimal needBetTotal=BigDecimal.ZERO;
            Integer nextLevel=0;
            List<BrazilWelfareDeliveryLogsEntity> list=new ArrayList<>();
            for (BrazilPlayerVipInfo playerVipInfo : vipInfo) {
                needDepositTotal=needDepositTotal.add(playerVipInfo.getLevelUpDepositAmount());
                needBetTotal=needBetTotal.add(playerVipInfo.getLevelUpBetAmount());
                //判断总计充值、投注是否达标
                if(playerRedisEntity.getPlayerInfo().getTotalin().compareTo(needDepositTotal)>-1
                        &&playerRedisEntity.getPlayerInfo().getBetSumValue().compareTo(needBetTotal)>-1
                &&playerVipInfo.getVipLevel()>playerRedisEntity.getPlayerInfo().getStatus()){
                    //玩家等级提升
                    nextLevel=playerVipInfo.getVipLevel();
                    //奖励日志生成
                    if(playerVipInfo.getRewardAmount().compareTo(BigDecimal.ZERO)==1){
                        //判断玩家是否已存在、不重复发放
                        Long count=brazilWelfareDeliveryLogsMapper.selectCount(
                                new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                                        .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerRedisEntity.getPlayerId())
                                        .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType,BaseConstants.CAROUSE_TYPE_UPGRADE)
                                        .eq(BrazilWelfareDeliveryLogsEntity::getRewardLevel,nextLevel)
                        );
                        if(count==0){
                            BrazilWelfareDeliveryLogsEntity welfareDeliveryLogsEntity = new BrazilWelfareDeliveryLogsEntity();
                            welfareDeliveryLogsEntity.setAgentId(playerRedisEntity.getAgentId());
                            welfareDeliveryLogsEntity.setPlayerId(playerRedisEntity.getPlayerId());
                            welfareDeliveryLogsEntity.setWelfareType(WELFARE_TYPE_UPGRADE_REWARDS);
                            welfareDeliveryLogsEntity.setOperateAmount(playerVipInfo.getRewardAmount());
                            welfareDeliveryLogsEntity.setStatisticalDate(LocalDate.now());
                            welfareDeliveryLogsEntity.setStatisticalTime(LocalDateTime.now());
                            welfareDeliveryLogsEntity.setStatus(0);
                            welfareDeliveryLogsEntity.setRewardLevel(nextLevel);
                            welfareDeliveryLogsEntity.setCreateTime(new Date());
                            list.add(welfareDeliveryLogsEntity);
                        }

                    }

                }

            }
            if(nextLevel>playerRedisEntity.getPlayerInfo().getStatus()){
                //更新玩家vip等级
                brazilPlayerInfoMapper.updatePlayerVipLevel(playerRedisEntity.getPlayerId(),nextLevel);
                String opNotes = String.format("玩家晋升VIP%s -> VIP%s。",(playerRedisEntity.getPlayerInfo().getStatus()),nextLevel);
                brazilOperatePlayerLogInfoService.createOperatePlayerLog(
                        playerRedisEntity.getPlayerId(),
                        "玩家",
                        opNotes,
                        BaseConstants.OP_PLAYER_LOG_CHANGE_INFO
                );
                //发送奖励log
                if(list.size()>0){
                    for (BrazilWelfareDeliveryLogsEntity entity : list) {
                        brazilWelfareDeliveryLogsMapper.insert(entity);
                    }

                }
            }
        }catch (ServiceBaseException e){
            throw new ServiceBaseException(e.getMessage());
        }catch (Exception e){
            throw new ServiceBaseException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }
}
