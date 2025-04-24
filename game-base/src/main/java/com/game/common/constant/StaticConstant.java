package com.game.common.constant;

/**
 * 静态常量类
 *
 * @author ZSH
 * @since 2023/2/28
 */
public class StaticConstant {
    public static final String PREFIX_ONLY_USER_TOKEN = "auth:";
    /**
     * 登录用户Token令牌缓存KEY前缀
     */
    public static final String PREFIX_USER_TOKEN = "prefix_user_token:";

    public static final String ONLINE_PLAYER_CACHE = "online:player:";

    /**
     * 登录密码错误次数
     */
    public static final String PLAYER_LOGIN_ERROR_NUM_CACHE = "player:login_error_num:";

    /**
     * 登录错误限制登录
     */
    public static final String PLAYER_LOGIN_ERROR_LOCK_CACHE = "player:login_error_lock:";

    /**
     * 登录错误限制登录
     */
    public static final String PLAYER_REFERRAL_DROP_LINK_NUM_CACHE = "player:referral_drop_link_num:";

    /**
     * 注册时多个ip被检测到，封禁这个账号-1小时
     */
    public static final String PLAYER_REGISTER_SameIp_Account_CACHE = "player:same_ip_account:";
    /**
     * 在线IP玩家限制
     */
    public static final String ONLINE_PLAYER_IP_RESTRICTIONS = "online:restrictions:ip:";
    /**
     * 在线设备id玩家限制
     */
    public static final String ONLINE_PLAYER_DEVICE_RESTRICTIONS = "online:restrictions:device:";
    /**
     * 正常状态
     */
    public static final Integer STATUS_NORMAL = 0;

    /**
     * 禁用状态
     */
    public static final Integer STATUS_DISABLE = -1;

    /**
     * 删除标志
     */
    public static final Integer DEL_FLAG_1 = 1;

    /**
     * 未删除
     */
    public static final Integer DEL_FLAG_0 = 0;


    public final static String X_ACCESS_TOKEN = "X-T";

    /**
     * 玩家充值
     */
    public static final Integer TRANSCATION_SELECT_TYPE_DEPOSIT = 1;//
    /**
     * 玩家提现
     */
    public static final Integer TRANSCATION_SELECT_TYPE_WITHDRAW = 2;//
    /**
     * 系统补分
     */
    public static final Integer TRANSCATION_SELECT_TYPE_SYS_DEPOSIT = 3;
    /**
     * 系统扣分
     */
    public static final Integer TRANSCATION_SELECT_TYPE_SYS_WITHDRAW = 4;
    /**
     * 转账
     */
    public static final Integer TRANSCATION_SELECT_TYPE_TRANSFER = 5;
    /**
     * 充值红利
     */
    public static final Integer TRANSCATION_SELECT_TYPE_RECHANGE_REWARD = 6;
    /*    ***
     * 投注返利
     *//*
    public static final Integer TRANSCATION_SELECT_TYPE_BET_REBATE = 6;
    *//**
     * 邀请奖励
     *//*
    public static final Integer TRANSCATION_SELECT_TYPE_INVITE_BONUS = 7;
    *//**
     * 邮件奖金
     *//*
    public static final Integer TRANSCATION_SELECT_TYPE_EMAIL_BONUS = 8;
    *//**
     * 礼包兑换奖金
     *//*
    public static final Integer TRANSCATION_SELECT_TYPE_GIFT_BOUNS = 9;*/


}
