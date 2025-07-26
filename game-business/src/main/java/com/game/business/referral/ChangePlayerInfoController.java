//package com.game.business.referral;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.player.PlayerService;
//import com.game.business.player.dto.in.RegisterPlayerInDto;
//import com.game.business.referral.dto.*;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import javax.servlet.http.HttpServletRequest;
//import javax.validation.constraints.NotEmpty;
//import javax.validation.constraints.NotNull;
//import java.util.List;
//
//@RestController
//@Api(tags = "玩家邀请")
//@Validated
//@RequestMapping("change")
//public class ChangePlayerInfoController {
//
//    @Resource
//    private ChangePlayerInfoService changePlayerInfoService;
//
//    @Resource
//    PlayerService playerService;
//
//    @PassToken
//    @GetMapping("changePlayerInfoCount")
//    @ApiOperation(value = "玩家邀请数据查询", notes = "玩家邀请数据查询")
//    public ProResult<ChangePlayerOutDto> changePlayerInfoCount() {
//        return ProResult.success(changePlayerInfoService.changePlayerInfoCount());
//    }
//
//    @GetMapping("effectiveBetting")
//    @ApiOperation(value = "获取玩家有效投注和总返利", notes = "获取玩家有效投注和总返利")
//    public ProResult<?> effectiveBetting() {
//        return ProResult.success(changePlayerInfoService.effectiveBetting());
//    }
//
//    @PassToken
//    @GetMapping("queryInviteCarouseConfigList")
//    @ApiOperation(value = "获取邀请活动配置以及是否可领取对应奖励", notes = "获取邀请活动配置以及是否可领取对应奖励")
//    public ProResult<InviteConfigDto> queryInviteCarouseConfigList() {
//        return ProResult.success(changePlayerInfoService.queryInviteCarouseConfigList());
//    }
//
//    @GetMapping("getInviteCarouseReward")
//    @ApiOperation(value = "领取对应邀请宝箱奖励", notes = "领取对应邀请宝箱奖励")
//    public ProResult<?> getInviteCarouseReward(@RequestParam Integer inviteNum, HttpServletRequest request) {
//        changePlayerInfoService.getInviteCarouseReward(inviteNum, request);
//        return ProResult.success();
//    }
//
//    @GetMapping("getMySubordinates")
//    @ApiOperation(value = "我的指示", notes = "我的指示")
//    public ProResult<MyInvitationDataOutDto> getMySubordinates() {
//        return ProResult.success(changePlayerInfoService.getMySubordinates());
//    }
//
//    @GetMapping("getContributingUsers")
//    @ApiOperation(value = "我的佣金", notes = "我的佣金")
//    public ProResult<IPage<SubordinateDataOutDto>> getContributingUsers(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize,
//                                                                        @ApiParam("开始日期") @NotEmpty(message = "Cannot be empty") String startTime,
//                                                                        @ApiParam("结束日期") @NotEmpty(message = "Cannot be empty") String endTime,
//                                                                        @ApiParam("游戏类型") Integer gameType) {
//        return ProResult.success(changePlayerInfoService.getContributingUsers(pageNo, pageSize, startTime, endTime, gameType));
//    }
//
//    @GetMapping("getContributingUsersDetails")
//    @ApiOperation(value = "我的佣金详情", notes = "我的佣金详情")
//    public ProResult<IPage<SubordinateDataDetailsOutDto>> getContributingUsersDetails(@ApiParam("页") Integer pageNo,
//                                                                                      @ApiParam("数量") Integer pageSize,
//                                                                                      @ApiParam("玩家账号") String playerId,
//                                                                                      @ApiParam("日期 yyyy-HH-mm") @NotEmpty(message = "Cannot be empty") String startTime,
//                                                                                      @ApiParam("游戏类型") @NotNull(message = "Cannot be empty") Integer gameType) {
//        return ProResult.success(changePlayerInfoService.getContributingUsersDetails(pageNo, pageSize, startTime, gameType, playerId));
//    }
//
//    @GetMapping("getContributingUsersSummaryDetails")
//    @ApiOperation(value = "我的佣金详情汇总", notes = "我的佣金详情汇总")
//    public ProResult<SubordinateDetailsSummaryOutDto> getContributingUsersSummaryDetails(@ApiParam("玩家账号") String playerId,
//                                                                                         @ApiParam("日期 yyyy-HH-mm") @NotEmpty(message = "Cannot be empty") String startTime,
//                                                                                         @ApiParam("游戏类型") @NotNull(message = "Cannot be empty") Integer gameType) {
//        return ProResult.success(changePlayerInfoService.getContributingUsersSummaryDetails(startTime, gameType, playerId));
//    }
//
//    @GetMapping("getPlayersSubordinate")
//    @ApiOperation(value = "我的表现", notes = "我的表现")
//    public ProResult<IPage<ContributingUsersOutDto>> getPlayersSubordinate(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getPlayersSubordinate(playerInDto));
//    }
//
//    @GetMapping("getPlayersSubordinateSummary")
//    @ApiOperation(value = "我的表现汇总", notes = "我的表现汇总")
//    public ProResult<ContributingUsersOutDtoSummary> getPlayersSubordinateSummary(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getPlayersSubordinateSummary(playerInDto));
//    }
//
//    @GetMapping("getPlayerSubordinate")
//    @ApiOperation(value = "所有数据", notes = "所有数据")
//    public ProResult<IPage<PlayerSubordinateOutDto>> getPlayerSubordinate(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getPlayerSubordinate(playerInDto));
//    }
//
//    @GetMapping("getPlayerSubordinateSummary")
//    @ApiOperation(value = "所有数据汇总", notes = "所有数据汇总")
//    public ProResult<PlayerSubordinateSummaryOutDto> getPlayerSubordinateSummary(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getPlayerSubordinateSummary(playerInDto));
//    }
//
//    @GetMapping("getRechargeStatistics")
//    @ApiOperation(value = "直接融资", notes = "直接融资")
//    public ProResult<IPage<RechargeStatisticsOutDto>> getRechargeStatistics(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getRechargeStatistics(playerInDto));
//    }
//
//    @GetMapping("getRechargeStatisticsSummary")
//    @ApiOperation(value = "直接融资汇总", notes = "直接融资汇总")
//    public ProResult<RechargeStatisticsSummaryOutDto> getRechargeStatisticsSummary(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getRechargeStatisticsSummary(playerInDto));
//    }
//
//    @GetMapping("getBettingStatistics")
//    @ApiOperation(value = "直接投注", notes = "直接投注")
//    public ProResult<IPage<BettingStatisticsOutDto>> getBettingStatistics(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getBettingStatistics(playerInDto));
//    }
//
//    @GetMapping("getBettingStatisticsSummary")
//    @ApiOperation(value = "直接投注汇总", notes = "直接投注汇总")
//    public ProResult<BettingStatisticsSummaryOutDto> getBettingStatisticsSummary(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getBettingStatisticsSummary(playerInDto));
//    }
//
//    @GetMapping("getBettingStatisticsDetails")
//    @ApiOperation(value = "直接投注详情", notes = "直接投注详情")
//    public ProResult<BettingStatisticsDetailsSummaryOutDto> getBettingStatisticsDetails(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize,
//                                                                                        @ApiParam("开始日期") @NotEmpty(message = "Cannot be empty") String startTime,
//                                                                                        @ApiParam("结束日期") @NotEmpty(message = "Cannot be empty") String endTime,
//                                                                                        @ApiParam("游戏类型") @NotNull(message = "Cannot be empty") Integer gameType,
//                                                                                        @ApiParam("玩家ID") @NotNull(message = "Cannot be empty") Long playerId) {
//        return ProResult.success(changePlayerInfoService.getBettingStatisticsDetails(pageNo, pageSize, startTime, endTime, gameType, playerId));
//    }
//
//    @GetMapping("getPlayerRegistrationInformation")
//    @ApiOperation(value = "直接数据", notes = "直接数据")
//    public ProResult<IPage<PlayerRegistrationInformationOutDto>> getPlayerRegistrationInformation(PlayerRegistrationInDto playerRegistrationInDto) {
//        return ProResult.success(changePlayerInfoService.getPlayerRegistrationInformation(playerRegistrationInDto));
//    }
//
//    @GetMapping("getSubordinateEvents")
//    @ApiOperation(value = "下属要求", notes = "下属要求")
//    public ProResult<IPage<SubordinateEventsOutDto>> getSubordinateEvents(@Validated PlayerInDto playerInDto) {
//        return ProResult.success(changePlayerInfoService.getSubordinateEvents(playerInDto));
//    }
//
//    @GetMapping("getCommissionRecords")
//    @ApiOperation(value = "订阅收藏", notes = "订阅收藏")
//    public ProResult<IPage<CommissionRecordsOutDto>> getCommissionRecords(@ApiParam("查询类型 1.当天 2.昨天 3.近7天 4.近30天 不传默认当天") Integer searchDay,
//                                                                          @ApiParam("页标") Integer pageNo, @ApiParam("页码") Integer pageSize) {
//        return ProResult.success(changePlayerInfoService.getCommissionRecords(searchDay, pageNo, pageSize));
//    }
//
//    @GetMapping("getCommissionRecordsAssemble")
//    @ApiOperation(value = "收藏品", notes = "收藏品")
//    public ProResult<?> getCommissionRecordsAssemble(@ApiParam("查询类型 1.当天 2.昨天 3.近7天 4.近30天 不传默认当天") Integer searchDay,
//                                                     @ApiParam("页标") Integer pageNo, @ApiParam("页码") Integer pageSize) {
//        return ProResult.success(changePlayerInfoService.getCommissionRecordsAssemble(searchDay, pageNo, pageSize));
//    }
//
//    @GetMapping("getTodayCommission")
//    @ApiOperation(value = "未领取佣金", notes = "未领取佣金")
//    public ProResult<TodayCommissionOutDto> getTodayCommission() {
//        return ProResult.success(changePlayerInfoService.getTodayCommission());
//    }
//
//    @GetMapping("getCommissionCollection")
//    @ApiOperation(value = "佣金领取", notes = "佣金领取")
//    public ProResult<?> getCommissionCollection() {
//        changePlayerInfoService.getCommissionCollection();
//        return ProResult.success();
//    }
//
//    @GetMapping("getContactInformation")
//    @ApiOperation(value = "邀请支持工具", notes = "邀请支持工具")
//    public ProResult<List<ContactInformationOutDto>> getContactInformation() {
//        return ProResult.success(changePlayerInfoService.getContactInformation());
//    }
//
//    @GetMapping("getGameBrandTree")
//    @ApiOperation(value = "游戏类型下拉框", notes = "游戏类型下拉框")
//    public ProResult<List<GameBrandTree>> getGameBrandTree() {
//        return ProResult.success(changePlayerInfoService.getGameBrandTree());
//    }
//
//    @GetMapping("getProportionalCommittee")
//    @ApiOperation(value = "比例委员会", notes = "比例委员会")
//    public ProResult<List<ProportionalCommitteeOutDto>> getProportionalCommittee() {
//        return ProResult.success(changePlayerInfoService.getProportionalCommittee());
//    }
//
//    @PostMapping("getNominatedJournalist")
//    @ApiOperation(value = "登记者提名", notes = "登记者提名")
//    public ProResult<?> getNominatedJournalist(@RequestBody @Validated RegisterPlayerInDto dto,HttpServletRequest request) {
//        dto.setReferralCode(ThreadLocalUserData.getUser().getPlayerId());
//        playerService.registerPlayer(dto,"2",request);
//        return ProResult.success();
//    }
//}
