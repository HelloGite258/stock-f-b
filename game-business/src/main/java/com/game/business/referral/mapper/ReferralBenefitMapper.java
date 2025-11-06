package com.game.business.referral.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.son.dto.UserSonBonusListOutDto;
import com.game.brazil.son.dto.UserSonDetailOutDto;
import com.game.business.referral.dto.*;
import com.game.utils.TimeQueryUtil;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;


/**
 * @author 13676
 * @date 2023-11-28
 */
@Mapper
public interface ReferralBenefitMapper {

    /**
     * @param agentId
     * @param playerId
     */
    InvitationCommissionOutDto getInvitationCommission(@Param("agentId") Long agentId, @Param("playerId") Long playerId);

    LowerLevelTotalBettingDataOutDto getLowerLevelTotalBettingData(@Param("agentId") Long agentId, @Param("playerId") Long playerId);

    LowerLevelTotalDataOutDto getLowerLevelTotalData(@Param("agentId") Long agentId, @Param("playerId") Long playerId);

    IPage<SubordinateDataOutDto> getContributingUsers(Page<SubordinateDataOutDto> page, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("gameType") Integer gameType, @Param("playerId") Long playerId);

    IPage<ContributingUsersOutDto> getPlayersSubordinate(Page<ContributingUsersOutDto> page, @Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    IPage<PlayerSubordinateOutDto> getPlayerSubordinate(Page<PlayerSubordinateOutDto> page, @Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    IPage<RechargeStatisticsOutDto> getRechargeStatistics(Page<RechargeStatisticsOutDto> page, @Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    List<RechargeStatisticsOutDto> getRechargeStatisticsList(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId, @Param("id") Long id);

    IPage<BettingStatisticsOutDto> getBettingStatistics(Page<BettingStatisticsOutDto> page, @Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    List<GameBrandTree> getGameBrandTree();

    IPage<PlayerRegistrationInformationOutDto> getPlayerRegistrationInformation(Page<PlayerRegistrationInformationOutDto> page, @Param("playerRegistrationInDto") PlayerRegistrationInDto playerRegistrationInDto, @Param("playerId") Long playerId);

    BigDecimal getTodayCommission(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery);

    IPage<CommissionRecordsOutDto> getCommissionRecords(Page<CommissionRecordsOutDto> page, @Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery, @Param("playerId") Long playerId, @Param("agentId") Long agentId);

    BigDecimal getCommissionRecordsAssemble(@Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery, @Param("playerId") Long playerId, @Param("agentId") Long agentId);

    IPage<SubordinateEventsOutDto> getSubordinateEvents(Page<SubordinateEventsOutDto> page, @Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId, @Param("agentId") Long agentId);

    Integer getPlayerReferralInfo(@Param("playerId") Long playerId);

    List<ContactInformationOutDto> getContactInformation();

    BettingStatisticsSummaryOutDto getBettingStatisticsSummary(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    RechargeStatisticsSummaryOutDto getRechargeStatisticsSummary(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    PlayerSubordinateSummaryOutDto getPlayerSubordinateSummary(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId, @Param("parentMatchId") String parentMatchId);

    PlayerSubordinateSummaryOutDto2 getPlayerSubordinateSummary2(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId, @Param("parentMatchId") String parentMatchId);

    ContributingUsersOutDtoSummary getPlayersSubordinateSummary(@Param("playerInDto") PlayerInDto playerInDto, @Param("playerId") Long playerId);

    IPage<SubordinateDataDetailsOutDto> getContributingUsersDetails(Page<SubordinateDataDetailsOutDto> page, @Param("startTime") String startTime,
                                                                    @Param("gameType") Integer gameType,
                                                                    @Param("playerId") Long playerId, @Param("playerAccount") String playerAccount);

    SubordinateDetailsSummaryOutDto getContributingUsersSummaryDetails(@Param("startTime") String startTime, @Param("gameType") Integer gameType, @Param("playerId") Long playerId, @Param("playerAccount") String playerAccount);

    IPage<BettingStatisticsDetailsOutDto> getBettingStatisticsDetails(Page<BettingStatisticsDetailsOutDto> page,
                                                                      @Param("startTime") String startTime,
                                                                      @Param("endTime") String endTime,
                                                                      @Param("gameType") Integer gameType,
                                                                      @Param("playerId") Long playerId);


    List<ProportionalCommitteeOutDto> getProportionalCommittee(@Param("agentId") Long agentId);

    @Update("update game_oc_referral_benefit_info set referral_status='1' where parent_player_info_pkid = #{playerId} and referral_status='0' and sum_date <= #{timeQuery.startTime}")
    void updateCompleteReferral(@Param("playerId") Long playerId, @Param("timeQuery") TimeQueryUtil.TimeQuery timeQuery);


    List<Long> queryChangePlayerInfoCounts(@Param("playerId") Long playerId, @Param("parentMatchId") String parentMatchId, @Param("path") Integer path);

    UserSonDto getSonAdd(@Param("son") List<Long> son, @Param("endTime") String endTime);
    Integer getSonAddCount(@Param("son") List<Long> son, @Param("endTime") String endTime);

    BigDecimal getCommission(@Param("transactionList") List<String> transactionList, @Param("playerId") Long playerId, String startDate, String endDate);

    List<UserSonDetailOutDto> querySonDetail(String startDate, String endDate, Long searchId, Long playerId);

    List<UserSonBonusListOutDto> queryRewardBonus(Integer type, Long playerId, List<String> transactionList);

    List<String> queryTransactionId(@Param("parentId") Long parentId);


}
