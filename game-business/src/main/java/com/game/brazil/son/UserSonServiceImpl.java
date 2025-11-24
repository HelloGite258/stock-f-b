package com.game.brazil.son;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.UserGameService;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.game.dto.UserInviteParamConfigDto;
import com.game.brazil.son.dto.*;
import com.game.business.referral.dto.*;
import com.game.business.referral.mapper.ReferralBenefitMapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerFake;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerReferralInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerFakeMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;


import static com.YLZ.game.constants.BaseConstants.WALLET_LOG_OPERATE_REFERRAL;

@Service
public class UserSonServiceImpl implements UserSonService {

    @Resource
    private ReferralBenefitMapper referralBenefitMapper;
    @Resource
    BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;
    @Resource
    RedisUtil redisUtil;
    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Resource
    UserGameService userGameService;

    @Resource
    private BrazilPlayerFakeMapper brazilPlayerFakeMapper;

    @Override
    public UserSonOutDto getUserSon() {
        UserSonOutDto userSonOutDto = new UserSonOutDto().setUser_id(ThreadLocalUserData.getUser().getPlayerId());
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(null);
//        Integer path = brazilPlayerInfoMapper.queryPlayerPathLength(ThreadLocalUserData.getUser().getPlayerId());
//        if (path == null) {
//            path = 0;
//        } else {
//            path = path - 1;
//        }
        List<Long> son = referralBenefitMapper.queryChangePlayerInfoCounts(ThreadLocalUserData.getUser().getPlayerId(), ("+" + ThreadLocalUserData.getUser().getPlayerId()), 1);

        List<Long> son2 = referralBenefitMapper.queryChangePlayerInfoCounts(ThreadLocalUserData.getUser().getPlayerId(), ("+" + ThreadLocalUserData.getUser().getPlayerId()), 2);

        UserSonDto sonAdd = null;
        UserSonDto sonAdd2 = null;
        if (son != null && !son.isEmpty()) {
            userSonOutDto.setSon(son.size());
            userSonOutDto.setSonDeposit(referralBenefitMapper.getSonAddCount(son, timeQuery.getEndTime()));
            sonAdd = referralBenefitMapper.getSonAdd(son, timeQuery.getEndTime());
            if (sonAdd != null) {
                userSonOutDto.setSon_add(sonAdd.getOperateAmount() != null ? sonAdd.getOperateAmount() : BigDecimal.ZERO);
                userSonOutDto.setSon_add_money(sonAdd.getTodayAmount() != null ? sonAdd.getTodayAmount() : BigDecimal.ZERO);
            }
            List<String> transactionList = referralBenefitMapper.queryTransactionId(ThreadLocalUserData.getUser().getPlayerId());
            BigDecimal commission = referralBenefitMapper.getCommission(transactionList, ThreadLocalUserData.getUser().getPlayerId(), null, null);
            userSonOutDto.setCommission(commission != null ? commission : BigDecimal.ZERO);
        }

        if (son2 != null && !son2.isEmpty()) {
            userSonOutDto.setSon2(son2.size());
            sonAdd2 = referralBenefitMapper.getSonAdd(son2, timeQuery.getEndTime());
            if (sonAdd2 != null) {
                userSonOutDto.setSon2_add(sonAdd2.getOperateAmount() != null ? sonAdd2.getOperateAmount() : BigDecimal.ZERO);
                userSonOutDto.setSon2_add_money(sonAdd2.getTodayAmount() != null ? sonAdd2.getTodayAmount() : BigDecimal.ZERO);
            }
//            BigDecimal commission = referralBenefitMapper.getCommission(son2, ThreadLocalUserData.getUser().getPlayerId());
            userSonOutDto.setCommission2(BigDecimal.ZERO);
        }
        BigDecimal reward = brazilWelfareDeliveryLogsMapper.queryTotalAgentRewardAmount(ThreadLocalUserData.getUser().getAgentId(), ThreadLocalUserData.getUser().getPlayerId());
        reward = reward == null ? BigDecimal.ZERO : reward;
        //获取宝箱的待领取奖励
        UserInviteConfigDto inviteConfigDto = userGameService.getInvite();
        for (UserInviteParamConfigDto datum : inviteConfigDto.getData()) {
            if (datum.getOpen() == 1) {
                reward = reward.add(datum.getPrize());
            }
        }

        userSonOutDto.setNo_get_reward(reward == null ? BigDecimal.ZERO : reward);

        return userSonOutDto;
    }

    @Override
    public UserSonTypeOutDto getUserTypeSon(Integer type) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery2(type);
        UserSonTypeOutDto dto = new UserSonTypeOutDto();
        PlayerRedisEntity playerId = ThreadLocalUserData.getUser();
        PlayerInDto playerInDto = new PlayerInDto();
        playerInDto.setStartTime(timeQuery.getStartTime());
        playerInDto.setEndTime(timeQuery.getEndTime());
        PlayerSubordinateSummaryOutDto playerSubordinateSummaryOutDto = referralBenefitMapper.getPlayerSubordinateSummary(playerInDto, playerId.getPlayerId(), "+" + playerId.getPlayerId());
        //充值人数
        dto.setAdd_people(playerSubordinateSummaryOutDto.getTotalSum());
        //首充人数
        dto.setFirst_add(playerSubordinateSummaryOutDto.getTotalRechargeSum());
        //直接下级
        Integer level1Count = brazilPlayerReferralInfoMapper.queryChildCount(playerId.getPlayerId(), timeQuery.getStartTime(), timeQuery.getEndTime());
        dto.setSon_1(level1Count);
        //所有下级充值
        dto.setSon_add_money_all(playerSubordinateSummaryOutDto.getTotalRechargeAmount() != null ? playerSubordinateSummaryOutDto.getTotalRechargeAmount() : BigDecimal.ZERO);
        //一级下级充值
        dto.setSon1_add_money(playerSubordinateSummaryOutDto.getDirectRechargeAmount() != null ? playerSubordinateSummaryOutDto.getDirectRechargeAmount() : BigDecimal.ZERO);
        List<String> transactionList = referralBenefitMapper.queryTransactionId(ThreadLocalUserData.getUser().getPlayerId());
        BigDecimal commission = referralBenefitMapper.getCommission(transactionList, ThreadLocalUserData.getUser().getPlayerId(), timeQuery.getStartTime(), timeQuery.getEndTime());
        //其他下级佣金
        dto.setCommission(commission != null ? commission : BigDecimal.ZERO);

        BigDecimal runningWaterMultiples;
        BigDecimal withdrawalAmount;
        BrazilPlayerFake brazilPlayerFake = brazilPlayerFakeMapper.selectById(ThreadLocalUserData.getUser().getPlayerId());

        //假流水倍数
        if (brazilPlayerFake != null && brazilPlayerFake.getWaterFakeData()) {
            runningWaterMultiples = brazilPlayerFake.getRunningWaterMultiples();
        } else {
            runningWaterMultiples = BigDecimal.ONE;
        }

        //假提现倍数
        if (brazilPlayerFake != null && brazilPlayerFake.getWithdrawFakeData()) {
            withdrawalAmount = brazilPlayerFake.getRunningWaterMultiples();
        } else {
            withdrawalAmount = BigDecimal.ONE;
        }

        PlayerSubordinateSummaryOutDto2 playerSubordinateSummaryOutDto2 = referralBenefitMapper.getPlayerSubordinateSummary2(playerInDto, playerId.getPlayerId(), "+" + playerId.getPlayerId());
        if (playerSubordinateSummaryOutDto2 != null) {
            dto.setBetting(playerSubordinateSummaryOutDto2.getBetSumValue().multiply(runningWaterMultiples));
            dto.setSon_out_money(playerSubordinateSummaryOutDto2.getWithdrawalAmount().multiply(withdrawalAmount));
            dto.setSon_out_money_num(playerSubordinateSummaryOutDto2.getTotalSum());
        }
        return dto;
    }

    @Override
    public UserSonTotal getUserTypeSon(Long id, UserSonInDto userSonInDto) {
        if (id != null && id == 1) {
            id = null;
        }
        UserSonTotal userSonTotal = new UserSonTotal();
        Date startTime = new Date(userSonInDto.getBegin() * 1000L);
        Date entTime = new Date(userSonInDto.getEnd() * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<RechargeStatisticsOutDto> list = referralBenefitMapper.getRechargeStatisticsList(new PlayerInDto()
                .setStartTime(sdf.format(startTime))
                .setEndTime(sdf.format(entTime)), player.getPlayerId(), id);
        if (list != null && !list.isEmpty()) {
            list.forEach(rechargeStatisticsOutDto -> {
                rechargeStatisticsOutDto.setChargingDifference(rechargeStatisticsOutDto.getTotalWithdrawal().subtract(rechargeStatisticsOutDto.getTotalRecharge()));
                userSonTotal.getList().add(new UserSonTotal.UserSonListDto()
                        .setAdd_money(rechargeStatisticsOutDto.getTotalRecharge())
                        .setCreate_time(rechargeStatisticsOutDto.getStatisticalTime())
                        .setWho_add_id(rechargeStatisticsOutDto.getId())
                        .setCommission(rechargeStatisticsOutDto.getTotalRecharge())
                                .setBetAmount(rechargeStatisticsOutDto.getBetAmount())
                        .setWho_add_lever(rechargeStatisticsOutDto.getLevel())
                        .setChild_count(rechargeStatisticsOutDto.getChildCount())
                        .setLogin_time(rechargeStatisticsOutDto.getLoginTime())
                        .setFirst_add(rechargeStatisticsOutDto.getTotalOutNumber() != null && rechargeStatisticsOutDto.getTotalOutNumber().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0));
            });
        }

        PlayerInDto playerInDto = new PlayerInDto();
        playerInDto.setStartTime(sdf.format(startTime));
        playerInDto.setEndTime(sdf.format(entTime));
        PlayerSubordinateSummaryOutDto playerSubordinateSummaryOutDto = referralBenefitMapper.getPlayerSubordinateSummary(playerInDto, player.getPlayerId(), "+" + player.getPlayerId());
        userSonTotal.getTotal().setAll_add(playerSubordinateSummaryOutDto.getTotalRechargeAmount());
        userSonTotal.getTotal().setFirst_add_all(playerSubordinateSummaryOutDto.getTotalRechargeSum());
        userSonTotal.getTotal().setSon1_add_money(playerSubordinateSummaryOutDto.getDirectRechargeAmount());
        userSonTotal.getTotal().setSon1_first_add(playerSubordinateSummaryOutDto.getDirectFirstDepositAmount());
        userSonTotal.getTotal().setSon2_add_money(playerSubordinateSummaryOutDto.getOtherRechargeAmount());
        userSonTotal.getTotal().setSon2_first_add(playerSubordinateSummaryOutDto.getDirectFirstRechargeAmount().subtract(playerSubordinateSummaryOutDto.getDirectFirstDepositAmount()));
        return userSonTotal;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getAgentReward(HttpServletRequest request) {
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        String taskExecuteCacheKey = "FB:PROCESS:AgentReward:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        Boolean isLock = false;
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            List<String> transactionList = referralBenefitMapper.queryTransactionId(ThreadLocalUserData.getUser().getPlayerId());
            //获取代理待领取佣金记录
            List<BrazilWelfareDeliveryLogsEntity> welfareDeliveryLogsEntityList = brazilWelfareDeliveryLogsMapper.selectList(
                    new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                            .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, playerRedisEntity.getAgentId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, playerRedisEntity.getPlayerId())
                            .eq(BrazilWelfareDeliveryLogsEntity::getStatus, 0)
                            .eq(BrazilWelfareDeliveryLogsEntity::getOrderStatus, true)
                            .in(BrazilWelfareDeliveryLogsEntity::getWelfareType, 1, 14)
                            .notIn(transactionList != null && !transactionList.isEmpty(), BrazilWelfareDeliveryLogsEntity::getTxid, transactionList));
            if (welfareDeliveryLogsEntityList != null && !welfareDeliveryLogsEntityList.isEmpty()) {
                //领取
                welfareDeliveryLogsEntityList.forEach(item -> {
                    //更新为已领取
                    item.setStatus(1);
                    item.setClickTime(LocalDateTime.now());
                    item.setClickIp(ThreadLocalUserData.getUserIp());
                    item.setOrderStatus(true);
                    //交易id
                    String txid = MD5Util.MD5Encode("agent" + System.currentTimeMillis() + playerRedisEntity.getPlayerId() + item.getRewardLevel(), "utf-8").toUpperCase(Locale.ROOT);
                    item.setTxid(txid);
                    brazilWelfareDeliveryLogsMapper.updateById(item);
                    //发送奖励
                    OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                    opPlayerBalanceInDto.setAgentId(playerRedisEntity.getAgentId());
                    opPlayerBalanceInDto.setPlayerId(playerRedisEntity.getPlayerId());
                    opPlayerBalanceInDto.setOpAmount(item.getOperateAmount());
                    opPlayerBalanceInDto.setOperateType(WALLET_LOG_OPERATE_REFERRAL);
                    opPlayerBalanceInDto.setOperator("一键领取");
                    opPlayerBalanceInDto.setCarouseId(null);
                    opPlayerBalanceInDto.setOperateSource("代理佣金");
                    opPlayerBalanceInDto.setRewardLevel(item.getRewardLevel());
                    opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                    opPlayerBalanceInDto.setCarouseType(item.getWelfareType());
                    opPlayerBalanceInDto.setTransactionId(txid);
                    //金币 福利日志 修改余额
                    brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
//                    if (vipInfo.getRate().compareTo(BigDecimal.ZERO) > 0) {
//                        //增加打码
//                        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
//                                playerRedisEntity.getAgentId(),
//                                playerRedisEntity.getPlayerId(),
//                                BigDecimal.ZERO,
//                                item.getOperateAmount(),
//                                BigDecimal.ZERO,
//                                vipInfo.getRate(),
//                                BaseConstants.CAROUSE_TYPE_UPGRADE,
//                                false);
//                    }
                });

            }
            //获取宝箱的待领取奖励
            UserInviteConfigDto inviteConfigDto = userGameService.getInvite();
            for (UserInviteParamConfigDto datum : inviteConfigDto.getData()) {
                if (datum.getOpen() == 1) {
                    userGameService.getInvite(datum.getId(), request);
                }
            }

        } catch (ServiceBaseException e) {
            throw new ServiceBaseException(e.getMessage());
        } catch (Exception e) {
            throw new ServiceBaseException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    @Override
    public List<UserSonDetailOutDto> querySonDetail(UserSonInDto userSonInDto) {
        Date startTime = new Date(userSonInDto.getBegin() * 1000L);
        Date entTime = new Date(userSonInDto.getEnd() * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startDate = sdf.format(startTime);
        String endDate = sdf.format(entTime);
        List<UserSonDetailOutDto> list = referralBenefitMapper.querySonDetail(startDate, endDate, userSonInDto.getId(), ThreadLocalUserData.getUser().getPlayerId());
        return list;
    }

    @Override
    public List<UserSonBonusListOutDto> queryRewardBonus(Integer type) {
        List<String> transactionList = referralBenefitMapper.queryTransactionId(ThreadLocalUserData.getUser().getPlayerId());
        List<UserSonBonusListOutDto> list = referralBenefitMapper.queryRewardBonus(type, ThreadLocalUserData.getUser().getPlayerId(), transactionList);
        return list;
    }
}
