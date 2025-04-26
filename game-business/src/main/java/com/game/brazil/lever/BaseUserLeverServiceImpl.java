package com.game.brazil.lever;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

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
    RedisUtil redisUtil;

    @Override
    public UserLeverDto getVipLever() {
        UserLeverDto playerLeverDto = new UserLeverDto();
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<BrazilPlayerVipInfo> vipInfo = brazilPlayerVipInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                        .eq(BrazilPlayerVipInfo::getAgentId, player.getAgentId()));
        Integer vipLever;
        if (player.getPlayerInfo().getStatus() != null) {
            vipLever = player.getPlayerInfo().getStatus() + 1;
        } else {
            vipLever = 1;
        }
        vipInfo.forEach(item -> {
            LeverDto leverDto = new LeverDto();
            leverDto.setId(item.getId());
            leverDto.setVip_lever(item.getVipLevel());
            leverDto.setNeed_deposit(item.getLevelUpDepositAmount());
            leverDto.setNeed_game(item.getLevelUpBetAmount());
            leverDto.setDay_send(item.getDaylyAmount());
            leverDto.setWeek_send(item.getWeeklyAmount());
            leverDto.setMonth_send(item.getMonthlyAmount());
            leverDto.setUp_bouns(item.getRewardAmount());
            leverDto.setWithdraw_max(item.getWithdrawMaxAmount());
            leverDto.setLimit_num(item.getWithdrawNum());
            if (item.getVipLevel()==vipLever) {
                playerLeverDto.setNext_lever(leverDto);
                playerLeverDto.setNeed_game(item.getLevelUpBetAmount());
                playerLeverDto.setNeed_deposit(item.getLevelUpDepositAmount());
            }
            playerLeverDto.getLever_list().add(leverDto);
        });

        //获取7天的日期
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 获取今天的日期
        LocalDate today = LocalDate.now();
        String beginDate=today.format(formatter);
        String endDate=today.minusDays(7).format(formatter);
        /*playerLeverDto.setBouns(brazilWelfareDeliveryLogsMapper.queryTotalVipRewardAmount(
                player.getAgentId(), player.getPlayerId(), WelfareConstants.WELFARE_TYPE_UPGRADE_REWARDS,beginDate,endDate
                )
        );*/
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
                            .between(BrazilWelfareDeliveryLogsEntity::getStatisticalDate,beginDate,endDate)
                            .last(" for update ")
            );
            if(list!=null&&list.size()>0){
                //获取vip信息
                BrazilPlayerVipInfo vipInfo=brazilPlayerVipInfoMapper.selectOne(
                        new LambdaQueryWrapper<BrazilPlayerVipInfo>()
                                .eq(BrazilPlayerVipInfo::getAgentId, playerRedisEntity.getAgentId())
                                .eq(BrazilPlayerVipInfo::getVipLevel,playerRedisEntity.getPlayerInfo().getStatus())
                                .last("limit 1")
                );
                if(vipInfo==null){
                    throw new ServiceBaseException("Vip level is not exist !");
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
                    opPlayerBalanceInDto.setTransactionId(MD5Util.MD5Encode("vip" + System.currentTimeMillis() + redEnvelope + playerRedisEntity.getPlayerId() + item.getRewardLevel(),"utf-8"));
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
}
