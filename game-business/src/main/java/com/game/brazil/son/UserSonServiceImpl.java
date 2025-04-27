package com.game.brazil.son;

import com.game.brazil.son.dto.UserSonInDto;
import com.game.brazil.son.dto.UserSonOutDto;
import com.game.brazil.son.dto.UserSonTotal;
import com.game.brazil.son.dto.UserSonTypeOutDto;
import com.game.business.referral.dto.*;
import com.game.business.referral.mapper.ReferralBenefitMapper;
import com.game.config.ThreadLocalUserData;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class UserSonServiceImpl implements UserSonService {

    @Resource
    private ReferralBenefitMapper referralBenefitMapper;

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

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
        List<Long> son = referralBenefitMapper.queryChangePlayerInfoCounts(ThreadLocalUserData.getUser().getPlayerId(),("+"+ThreadLocalUserData.getUser().getPlayerId()), 1);

        List<Long> son2 = referralBenefitMapper.queryChangePlayerInfoCounts(ThreadLocalUserData.getUser().getPlayerId(),("+"+ThreadLocalUserData.getUser().getPlayerId()), 2);

        UserSonDto sonAdd = null;
        UserSonDto sonAdd2 = null;
        if (son != null && !son.isEmpty()) {
            userSonOutDto.setSon(son.size());
            sonAdd = referralBenefitMapper.getSonAdd(son, timeQuery.getEndTime());
            if (sonAdd != null) {
                userSonOutDto.setSon_add(sonAdd.getOperateAmount() != null ? sonAdd.getOperateAmount() : BigDecimal.ZERO);
                userSonOutDto.setSon_add_money(sonAdd.getTodayAmount() != null ? sonAdd.getTodayAmount() : BigDecimal.ZERO);
            }
            BigDecimal commission = referralBenefitMapper.getCommission(son, ThreadLocalUserData.getUser().getPlayerId());
            userSonOutDto.setCommission(commission != null ? commission : BigDecimal.ZERO);
        }

        if (son2 != null && !son2.isEmpty()) {
            userSonOutDto.setSon2(son2.size());
            sonAdd2 = referralBenefitMapper.getSonAdd(son2, timeQuery.getEndTime());
            if (sonAdd2 != null) {
                userSonOutDto.setSon2_add(sonAdd2.getOperateAmount() != null ? sonAdd2.getOperateAmount() : BigDecimal.ZERO);
                userSonOutDto.setSon2_add_money(sonAdd2.getTodayAmount() != null ? sonAdd2.getTodayAmount() : BigDecimal.ZERO);
            }
            BigDecimal commission = referralBenefitMapper.getCommission(son2, ThreadLocalUserData.getUser().getPlayerId());
            userSonOutDto.setCommission2(commission != null ? commission : BigDecimal.ZERO);
        }

        return userSonOutDto;
    }

    @Override
    public UserSonTypeOutDto getUserTypeSon(Integer type) {
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(type);
        UserSonTypeOutDto dto = new UserSonTypeOutDto();
        PlayerRedisEntity playerId = ThreadLocalUserData.getUser();
        PlayerInDto playerInDto = new PlayerInDto();
        playerInDto.setStartTime(timeQuery.getStartTime());
        playerInDto.setEndTime(timeQuery.getEndTime());

        PlayerSubordinateSummaryOutDto playerSubordinateSummaryOutDto = referralBenefitMapper.getPlayerSubordinateSummary(playerInDto, playerId.getPlayerId());
        LowerLevelTotalDataOutDto lowerLevelTotalDataOutDto = referralBenefitMapper.getLowerLevelTotalData(playerId.getAgentId(), playerId.getPlayerId());
        dto.setAdd_people(playerSubordinateSummaryOutDto.getTotalSum());
        dto.setFirst_add(playerSubordinateSummaryOutDto.getTotalRechargeSum());
        dto.setSon_add_money_all(playerSubordinateSummaryOutDto.getTotalRechargeAmount());
        dto.setSon1_add_money(playerSubordinateSummaryOutDto.getDirectRechargeAmount());
        dto.setSon_1(lowerLevelTotalDataOutDto.getEffectivePlayerCount());
        dto.setCommission(lowerLevelTotalDataOutDto.getTotalRevenue());
        return dto;
    }

    @Override
    public UserSonTotal getUserTypeSon(Long id, UserSonInDto userSonInDto) {
        UserSonTotal userSonTotal = new UserSonTotal();
        Date startTime = new Date(userSonInDto.getBegin() * 1000L);
        Date entTime = new Date(userSonInDto.getEnd() * 1000L);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        List<RechargeStatisticsOutDto> list = referralBenefitMapper.getRechargeStatisticsList(new PlayerInDto()
                .setStartTime(sdf.format(startTime))
                .setEndTime(sdf.format(entTime)), player.getPlayerId(), null);
        if (list != null && !list.isEmpty()) {
            list.forEach(rechargeStatisticsOutDto -> {
                userSonTotal.getList().add(new UserSonTotal.UserSonListDto()
                        .setAdd_money(rechargeStatisticsOutDto.getTotalRecharge())
                        .setCreate_time(rechargeStatisticsOutDto.getStatisticalTime())
                        .setWho_add_id(rechargeStatisticsOutDto.getId())
                        .setCommission(rechargeStatisticsOutDto.getTotalRecharge())
                        .setWho_add_lever(rechargeStatisticsOutDto.getLevel())
                                .setChild_count(rechargeStatisticsOutDto.getChildCount())
                                .setLogin_time(rechargeStatisticsOutDto.getLoginTime())
                        .setFirst_add(rechargeStatisticsOutDto.getTotalOutNumber() != null && rechargeStatisticsOutDto.getTotalOutNumber().compareTo(BigDecimal.ZERO) > 0 ? 1 : 0));
            });
        }

        PlayerInDto playerInDto = new PlayerInDto();
        playerInDto.setStartTime(sdf.format(startTime));
        playerInDto.setEndTime(sdf.format(entTime));
        PlayerSubordinateSummaryOutDto playerSubordinateSummaryOutDto = referralBenefitMapper.getPlayerSubordinateSummary(playerInDto, player.getPlayerId());
        userSonTotal.getTotal().setAll_add(playerSubordinateSummaryOutDto.getTotalRechargeAmount());
        userSonTotal.getTotal().setFirst_add_all(playerSubordinateSummaryOutDto.getTotalRechargeSum());
        userSonTotal.getTotal().setSon1_add_money(playerSubordinateSummaryOutDto.getDirectRechargeAmount());
        userSonTotal.getTotal().setSon1_first_add(playerSubordinateSummaryOutDto.getDirectFirstDepositAmount());
        userSonTotal.getTotal().setSon2_add_money(playerSubordinateSummaryOutDto.getOtherRechargeAmount());
        userSonTotal.getTotal().setSon2_first_add(playerSubordinateSummaryOutDto.getDirectFirstRechargeAmount().subtract(playerSubordinateSummaryOutDto.getDirectFirstDepositAmount()));
        return userSonTotal;
    }
}
