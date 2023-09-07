package com.game.common.constant;

/**
 * 静态常量类
 *
 * @author ZSH
 * @since 2023/2/28
 */
public class StaticConstant {


    //通用状态 0可用 1禁用
    public static final Integer STATUS_0=0;//可用
    public static final Integer STATUS_1=1;//禁用

    // TODO 钱包相关 --begin

    //玩家钱包类型
    public static final Integer WALLET_REAL=1;//真金钱包
    public static final Integer WALLET_ACTIVITY=2;//彩金钱包

    //玩家钱包日志操作类型
    public static final Integer WALLET_LOG_OPERATE_UP=1;//系统上分
    public static final Integer WALLET_LOG_OPERATE_DOWN=2;//系统下分
    public static final Integer WALLET_LOG_OPERATE_DEPOSIT=3;//充值
    public static final Integer WALLET_LOG_OPERATE_WITHDRAW=4;//提现
    public static final Integer WALLET_LOG_OPERATE_BET=5;//投注
    public static final Integer WALLET_LOG_OPERATE_PAYOFF=6;//派彩
    public static final Integer WALLET_LOG_OPERATE_REFERRAL=7;//分佣

    //hash转账钱包日志相关操作类型
    public static final Integer TRANSFER_LOG_OPERATE_WITHDRAW=1;//提现转账
    public static final Integer TRANSFER_LOG_OPERATE_PAYOFF=2;//派彩
    public static final Integer TRANSFER_LOG_OPERATE_LOTTERY_REWARD=3;//彩票开奖
    // TODO 钱包相关 --end



    //HASH TRX货币与sun的转换倍率
    public static final Long HASH_TRX_SUM = 1_000_000L;
    public static final Long HASH_TRX_MIN_SUM = 10L * 1;
    public static final Long HASH_TRX_MAX_SUM = 1_000_000L * 10000;

    //玩家赢-即我方输
    public static final Integer GAME_WIN_LOSE_RESULT_LOSE = 0;
    //玩家输-即我方赢
    public static final Integer GAME_WIN_LOSE_RESULT_WIN = 1;
    //打平
    public static final Integer GAME_WIN_LOSE_RESULT_TIE = 2;

    //TODO 彩票游戏相关常量类 --begin
    //彩票游戏 盘口状态-投注中
    public static final Integer LOTTERY_GAME_STATUS_BETTING=0;
    //彩票游戏 盘口状态-已结束
    public static final Integer LOTTERY_GAME_STATUS_END=1;
    //彩票游戏 盘口状态-封盘
    public static final Integer LOTTERY_GAME_STATUS_CLOSURE=2;
    //彩票游戏 盘口状态-过期（无人投注）
    public static final Integer LOTTERY_GAME_STATUS_EXPIRED=3;
    //彩票游戏 盘口状态-开奖发生错误
    public static final Integer LOTTERY_GAME_STATUS_ERROR=4;
    //彩票游戏 投注时长 单位秒
    public static final Long LOTTERY_BETTING_TIME=60L;
    //彩票游戏 封盘时长 单位秒
    public static final Long LOTTERY_CLOSURE_TIME=10L;
    //TODO 彩票游戏相关常量类 --end

    //TODO 游戏类型-GAME_TYPE--BEGIN

    //单双
    public static final String GAME_TYPE_SINGLE_DOUBLE="hashSingleOrDouble";
    //和值单双
    public static final String GAME_TYPE_SUM="hashSingleOrDouble";
    //牛牛
    public static final String GAME_TYPE_DOU_NIU="hashDouniu";
    //彩票
    public static final String GAME_TYPE_LOTTERY="hashLottery";

    //TODO 游戏类型-GAME_TYPE--END

    //TODO 分佣奖励领取状态

    //待领取
    public static final Integer REFERRAL_STATUS_WAIT=0;
    //已领取
    public static final Integer REFERRAL_STATUS_RECEIVE=1;
    //已失效
    public static final Integer REFERRAL_STATUS_INVALID=2;

    //TODO 分佣奖励领取状态

}
