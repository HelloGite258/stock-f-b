package com.game.business.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.player.hashPlayer.dto.QueryPlayerBaseInfoOutDto;
import com.game.business.system.customerCustomerServiceConfiguration.CustomerServiceConfigurationEntity;
import com.game.business.dto.in.*;
import com.game.business.dto.out.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface HashCommonService {


    /**
     * 玩家注册
     *
     * @param dto
     */
    void createPlayer(CreatePlayerInDto dto) throws Exception;

    /**
     * 玩家登录
     *
     * @param dto
     * @return
     */
    PlayerLoginOutDto playerLogin(PlayerLoginInDto dto, HttpServletRequest servletRequest);

    /**
     * 玩家退出登录
     *
     * @param servletRequest
     */
    void playerLoginOut(HttpServletRequest servletRequest);

    /**
     * 玩家密码修改
     * @param dto
     * @param request
     */
    void modifyPassword(ModifyPasswordInDto dto, HttpServletRequest request);


    /**
     * 查询玩家基础信息
     *
     * @param servletRequest
     * @return
     */
    QueryPlayerBaseInfoOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest);

    /**
     * 绑定提现密码
     *
     * @param dto
     * @param servletRequest
     */
    void bindWithdrawPassword(BindWithdrawPasswordInDto dto, HttpServletRequest servletRequest);

    /**
     * 绑定地址
     * @param address
     * @param request
     */
    void bindAddress(String address, HttpServletRequest request);

    /**
     * 修改提现密码
     *
     * @param dto
     * @param servletRequest
     */
    void changeWithdrawPassword(ChangeWithdrawPasswordInDto dto, HttpServletRequest servletRequest);

    /**
     * 玩家手动刷新充值
     *
     * @param servletRequest
     */
    RefreshDepositOutDto refreshDeposit(HttpServletRequest servletRequest);

    /**
     * 玩家提现
     *
     * @param dto
     * @param servletRequest
     */
    void playerWithdraw(PlayerWithdrawInDto dto, HttpServletRequest servletRequest);

    /**
     * 获取当前彩票信息
     *
     * @return
     */
    QueryLotteryGameDetailOutDto queryLotteryGameDetail();

    /**
     * 获取上一期彩票开奖信息
     *
     * @return
     */
    QueryLotteryGameDetailPreResultOutDto queryLotteryPreResultGameDetail();

    /**
     * 彩票投注请求
     *
     * @param dto
     * @param servletRequest
     * @return
     */
    PlayerBetOutDto playerBet(PlayerBetInDto dto, HttpServletRequest servletRequest);

    /**
     * 获取玩家交易记录
     *
     * @param dto
     * @param servletRequest
     * @return
     */
    IPage<PlayerTrscationRecordsOutDto> queryPlayerTransactionRecords(PlayerTrscationRecordsInDto dto, HttpServletRequest servletRequest);

    /**
     * 获取游戏列表
     *
     * @return 启用的游戏列表
     */
    List<QueryGameListOutDto> queryHashGameList(String gameCategory);

    /**
     * 查询彩票游戏的相关配置
     * @return
     */
    QueryLotteryConfigOutDto queryLotteryConfig();

    /**
     * 分页查询彩票投注游戏记录
     * @param inDto
     * @param servletRequest
     * @return
     */
    IPage<QueryLotterGameLogOutDto> queryLotteryGameLog(QueryLotterGameLogInDto inDto,HttpServletRequest servletRequest);

    /**
     * 分页查询hash游戏记录
     * @param inDto
     * @param servletRequest
     * @return
     */
    IPage<QueryHashGameLogOutDto> queryHashGameLog(QueryHashGameLogInDto inDto,HttpServletRequest servletRequest);

    /**
     * 分页查询彩票历史开奖记录
     * @param dto
     * @return
     */
    IPage<QueryLotteryHistoryListOutDto> queryLotteryHistory(BasePageInDto dto);

    /**
     * 查询推广配置
     * @return
     */
    List<QueryReferralConfigOutDto> queryReferralConfigs();

    /**
     * 一键领取待领取的佣金
     * @param servletRequest
     */
    void receiveReferralAmount(HttpServletRequest servletRequest);

    /**
     * 查询分佣-待领取和已领取的
     * @param servletRequest
     * @return
     */
    QueryReferralAmountDetailOutDto queryReferralAmountDetail(HttpServletRequest servletRequest);

    /**
     * 查询分佣-下级玩家明细
     * @param inDto
     * @param request
     * @return
     */
    List<QueryReferralDetailOutDto> queryReferralDetail(QueryReferralDetailInDto inDto,HttpServletRequest request);

    /**
     * 真彩转换
     * @param num
     * @param request
     */
    void conversion(String num, HttpServletRequest request);

    List<CustomerServiceConfigurationEntity> getCustomerServiceContactInformation();
}
