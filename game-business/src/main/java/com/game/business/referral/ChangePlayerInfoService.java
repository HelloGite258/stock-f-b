package com.game.business.referral;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.referral.dto.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

public interface ChangePlayerInfoService {
    ChangePlayerOutDto changePlayerInfoCount();

    List<ChangePlayerInfoOutDto> effectiveBetting();

    /**
     * 获取邀请奖励信息
     *
     * @return
     */
    InviteConfigDto queryInviteCarouseConfigList();

    /**
     * 领取对应邀请人数的奖励
     *
     * @param inviteNum
     */
    void getInviteCarouseReward(Integer inviteNum, HttpServletRequest request);

    /**
     * 获取收益总数居
     *
     * @return MyInvitationDataOutDto
     */
    MyInvitationDataOutDto getMySubordinates();

    IPage<SubordinateDataOutDto> getContributingUsers(Integer pageNo, Integer pageSize, String startTime, String endTime, Integer gameType);

    IPage<ContributingUsersOutDto> getPlayersSubordinate(PlayerInDto playerInDto);

    IPage<PlayerSubordinateOutDto> getPlayerSubordinate(PlayerInDto playerInDto);

    IPage<RechargeStatisticsOutDto> getRechargeStatistics(PlayerInDto playerInDto);

    IPage<BettingStatisticsOutDto> getBettingStatistics(PlayerInDto playerInDto);

    List<GameBrandTree> getGameBrandTree();

    IPage<PlayerRegistrationInformationOutDto> getPlayerRegistrationInformation(PlayerRegistrationInDto playerRegistrationInDto);

    TodayCommissionOutDto getTodayCommission();

    IPage<CommissionRecordsOutDto> getCommissionRecords(Integer searchDay, Integer pageNo, Integer pageSize);

    BigDecimal getCommissionRecordsAssemble(Integer searchDay, Integer pageNo, Integer pageSize);

    IPage<SubordinateEventsOutDto> getSubordinateEvents(PlayerInDto playerInDto);

    void getCommissionCollection();

    List<ContactInformationOutDto> getContactInformation();

    BettingStatisticsSummaryOutDto getBettingStatisticsSummary(PlayerInDto playerInDto);

    RechargeStatisticsSummaryOutDto getRechargeStatisticsSummary(PlayerInDto playerInDto);

    PlayerSubordinateSummaryOutDto getPlayerSubordinateSummary(PlayerInDto playerInDto);

    ContributingUsersOutDtoSummary getPlayersSubordinateSummary(PlayerInDto playerInDto);

    IPage<SubordinateDataDetailsOutDto> getContributingUsersDetails(Integer pageNo, Integer pageSize, String startTime, Integer gameType, String playerId);

    SubordinateDetailsSummaryOutDto getContributingUsersSummaryDetails(String startTime, Integer gameType, String playerId);

    BettingStatisticsDetailsSummaryOutDto getBettingStatisticsDetails(Integer pageNo, Integer pageSize, String startTime, String endTime, Integer gameType, Long playerId);

    List<ProportionalCommitteeOutDto> getProportionalCommittee();

}
