package com.game.business.referral;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.referral.dto.*;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Api(tags = "玩家邀请")
@RequestMapping("change")
public class ChangePlayerInfoController {

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @PassToken
    @GetMapping("changePlayerInfoCount")
    @ApiOperation(value = "玩家邀请数据查询", notes = "玩家邀请数据查询")
    public ProResult<ChangePlayerOutDto> changePlayerInfoCount() {
        return ProResult.success(changePlayerInfoService.changePlayerInfoCount());
    }

    @GetMapping("effectiveBetting")
    @ApiOperation(value = "获取玩家有效投注和总返利", notes = "获取玩家有效投注和总返利")
    public ProResult<?> effectiveBetting() {
        return ProResult.success(changePlayerInfoService.effectiveBetting());
    }

    @PassToken
    @GetMapping("queryInviteCarouseConfigList")
    @ApiOperation(value = "获取邀请活动配置以及是否可领取对应奖励", notes = "获取邀请活动配置以及是否可领取对应奖励")
    public ProResult<InviteConfigDto> queryInviteCarouseConfigList() {
        return ProResult.success(changePlayerInfoService.queryInviteCarouseConfigList());
    }

    @GetMapping("getInviteCarouseReward")
    @ApiOperation(value = "领取对应邀请宝箱奖励", notes = "领取对应邀请宝箱奖励")
    public ProResult<?> getInviteCarouseReward(@RequestParam Integer inviteNum, HttpServletRequest request) {
        changePlayerInfoService.getInviteCarouseReward(inviteNum, request);
        return ProResult.success();
    }

    @GetMapping("getMySubordinates")
    @ApiOperation(value = "获取收益总数居", notes = "获取收益总数居")
    public ProResult<MyInvitationDataOutDto> getMySubordinates() {
        return ProResult.success(changePlayerInfoService.getMySubordinates());
    }

    @GetMapping("getGameBrandTree")
    @ApiOperation(value = "游戏品牌下拉框", notes = "游戏品牌下拉框")
    public ProResult<List<GameBrandTree>> getGameBrandTree() {
        return ProResult.success(changePlayerInfoService.getGameBrandTree());
    }

    @GetMapping("getContributingUsers")
    @ApiOperation(value = "获取游戏收益", notes = "获取游戏收益")
    public ProResult<IPage<SubordinateDataOutDto>> getContributingUsers(@ApiParam("页") Integer pageNo, @ApiParam("数量") Integer pageSize,
                                                                        @ApiParam("开始日期") String startTime, @ApiParam("结束日期") String endTime,
                                                                        @ApiParam("游戏品牌类型") Integer gameType) {
        return ProResult.success(changePlayerInfoService.getContributingUsers(pageNo, pageSize, startTime, endTime, gameType));
    }

    @GetMapping("getPlayersSubordinate")
    @ApiOperation(value = "获取直接下级玩家", notes = "获取直接下级玩家")
    public ProResult<IPage<ContributingUsersOutDto>> getPlayersSubordinate(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getPlayersSubordinate(playerInDto));
    }

    @GetMapping("getPlayerSubordinate")
    @ApiOperation(value = "获取所有下级玩家", notes = "获取所有下级玩家")
    public ProResult<IPage<PlayerSubordinateOutDto>> getPlayerSubordinate(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getPlayerSubordinate(playerInDto));
    }

    @GetMapping("getRechargeStatistics")
    @ApiOperation(value = "下级玩家充提统计", notes = "下级玩家充提统计")
    public ProResult<IPage<RechargeStatisticsOutDto>> getRechargeStatistics(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getRechargeStatistics(playerInDto));
    }

    @GetMapping("getBettingStatistics")
    @ApiOperation(value = "下级玩家投注统计", notes = "下级玩家充提统计")
    public ProResult<IPage<BettingStatisticsOutDto>> getBettingStatistics(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getBettingStatistics(playerInDto));
    }

    @GetMapping("getBettingStatisticsSummary")
    @ApiOperation(value = "下级玩家投注汇总", notes = "下级玩家充提统计")
    public ProResult<BettingStatisticsSummaryOutDto> getBettingStatisticsSummary(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getBettingStatisticsSummary(playerInDto));
    }

    @GetMapping("getPlayerRegistrationInformation")
    @ApiOperation(value = "下级玩家注册信息", notes = "下级玩家注册信息")
    public ProResult<IPage<PlayerRegistrationInformationOutDto>> getPlayerRegistrationInformation(PlayerRegistrationInDto playerRegistrationInDto) {
        return ProResult.success(changePlayerInfoService.getPlayerRegistrationInformation(playerRegistrationInDto));
    }

    @GetMapping("getTodayCommission")
    @ApiOperation(value = "未领取佣金", notes = "未领取佣金")
    public ProResult<TodayCommissionOutDto> getTodayCommission() {
        return ProResult.success(changePlayerInfoService.getTodayCommission());
    }

    @GetMapping("getCommissionRecords")
    @ApiOperation(value = "佣金记录", notes = "佣金记录")
    public ProResult<IPage<CommissionRecordsOutDto>> getCommissionRecords(@ApiParam("查询类型 1.当天 2.昨天 3.近7天 4.近30天 不传默认当天") Integer searchDay, @ApiParam("页标") Integer pageNo, @ApiParam("页码") Integer pageSize) {
        return ProResult.success(changePlayerInfoService.getCommissionRecords(searchDay, pageNo, pageSize));
    }

    @GetMapping("getCommissionRecordsAssemble")
    @ApiOperation(value = "佣金记录总值", notes = "佣金记录总值")
    public ProResult<?> getCommissionRecordsAssemble(@ApiParam("查询类型 1.当天 2.昨天 3.近7天 4.近30天 不传默认当天") Integer searchDay, @ApiParam("页标") Integer pageNo, @ApiParam("页码") Integer pageSize) {
        return ProResult.success(changePlayerInfoService.getCommissionRecordsAssemble(searchDay, pageNo, pageSize));
    }

    @GetMapping("getSubordinateEvents")
    @ApiOperation(value = "下级佣金事件", notes = "下级佣金事件")
    public ProResult<IPage<SubordinateEventsOutDto>> getSubordinateEvents(PlayerInDto playerInDto) {
        return ProResult.success(changePlayerInfoService.getSubordinateEvents(playerInDto));
    }

    @GetMapping("getCommissionCollection")
    @ApiOperation(value = "佣金领取", notes = "佣金领取")
    public ProResult<?> getCommissionCollection() {
        changePlayerInfoService.getCommissionCollection();
        return ProResult.success();
    }

    @GetMapping("getContactInformation")
    @ApiOperation(value = "邀请支持工具", notes = "邀请支持工具")
    public ProResult<List<ContactInformationOutDto>> getContactInformation(){
        return ProResult.success(changePlayerInfoService.getContactInformation());
    }
}
