package com.game.enums;

import lombok.Getter;

public enum ServiceErrorCode {

    /**
     * 通用错误
     */
    ERROR999("999", ""),

    /**
     * 无效请求
     */
    ERROR1001("1001", "Invaild request!"),
    /**
     * 余额不足
     */
    ERROR1002("1002", "Insufficient balance!"),
    /**
     * 非奖励电子邮件
     */
    ERROR1003("1003", "Non reward emails cannot be claimed!"),
    /**
     * 奖励已领取
     */
    ERROR1004("1004", "Reward has been claimed!"),
    /**
     * 代理信息错误
     */
    ERROR1005("1005", "Agent Info error!"),
    /**
     * 玩家帐户为空
     */
    ERROR1006("1006", "Player account is empty!"),
    /**
     * 手机验证失败
     */
    ERROR1007("1007", "Verify phone fail!"),
    /**
     * 暂不支持邮箱验证
     */
    ERROR1008("1008", "Email verification is not supported yet!"),
    /**
     * 银行账户已存在
     */
    ERROR1009("1009", "Bank account already exists!"),
    /**
     * 推荐码无效
     */
    ERROR1010("1010", "The referral code is invalid!"),
    /**
     * 验证码已过期
     */
    ERROR1011("1011", "code expired!"),
    /**
     * 验证码错误
     */
    ERROR1012("1012", "code wrong!"),
    /**
     * 用户名或密码不正确
     */
    ERROR1013("1013", "Username Or Password Is Incorrect!"),
    /**
     * 此帐户已存在
     */
    ERROR1014("1014", "This account already exists!"),
    /**
     * 帐户仅支持大写或小写英文、数字和下划线(6-15位，必须包含字母)
     */
    ERROR1015("1015", "The account only supports uppercase or lowercase English, numbers, and underscores (6-15 digits, must contain letters)!"),
    /**
     * 类型错误
     */
    ERROR1016("1016", "Type error!"),
    /**
     * 银行信息已存在
     */
    ERROR1017("1017", "Bank Info already exist!"),
    /**
     * 虚拟地址已存在
     */
    ERROR1018("1018", "Virtual address already exist!"),
    /**
     * 用户不存在
     */
    ERROR1019("1019", "Player is not exist!"),
    /**
     * 手机号不正确
     */
    ERROR1020("1020", "Phone number is incorrect!"),
    /**
     * 邮件地址不正确
     */
    ERROR1021("1021", "Mail address is incorrect!"),
    /**
     * 手机验证错误
     */
    ERROR1022("1022", "Mobile phone number verification failed!"),
    /**
     * 未知类型
     */
    ERROR1023("1023", "Unknow type!"),
    /**
     * 订单不存在
     */
    ERROR1024("1024", "Order is not exist!"),
    /**
     * 参数传输类型错误
     */
    ERROR1025("1025", "Wrong parameter transfer type!"),
    /**
     * 未知游戏
     */
    ERROR1026("1026", "Unknow game!"),
    /**
     * 提现时间错误
     */
    ERROR1027("1027", "The withdraw time is wrong!"),
    /**
     * 提现金额错误
     */
    ERROR1028("1028", "The withdraw amount is wrong!"),
    /**
     * 提现的打码需求未完成
     */
    ERROR1029("1029", "The number of bets for withdrawal has not been completed!"),
    /**
     * 奖励不存在
     */
    ERROR1030("1030", "The reward does not exist!"),
    /**
     * 奖励已被领取
     */
    ERROR1031("1031", "The reward has been claimed!"),
    /**
     * 奖励过期
     */
    ERROR1032("1032", "The reward has expired!"),
    /**
     * 旧密码不正确
     */
    ERROR1033("1033", "The old password is incorrect!"),
    /**
     * 安全密码已绑定
     */
    ERROR1034("1034", "Security password has been bound!"),
    /**
     * WEB配置
     */
    ERROR1035("1035", "Website not configured!"),
    /**
     * 银行额度不可用
     */
    ERROR1036("1036", "Bank limit is unavailable!"),
    /**
     * 银行不可用
     */
    ERROR1037("1037", "Bank is unavailable!"),
    /**
     * 礼包码为空
     */
    ERROR1038("1038", "Code is empty!"),
    /**
     * 礼包码无效
     */
    ERROR1039("1039", "Code is invalid!"),
    /**
     * 礼包码已使用
     */
    ERROR1040("1040", "Code is used!"),
    /**
     * 银行卡信息错误
     */
    ERROR1041("1041", "Your bank card information is wrong!"),
    /**
     * 暂无可用银行卡
     */
    ERROR1042("1042", "No bank cards available yet!"),
    /**
     * 正在处理，请稍候
     */
    ERROR1043("1043", "Processing, please wait!"),
    /**
     * 充值金额无效
     */
    ERROR1044("1044", "Invalid recharge amount!"),
    /**
     * 您的虚拟地址信息错误
     */
    ERROR1045("1045", "Your Virtual Address information is wrong!"),
    /**
     * 虚拟支付配置取消设置
     */
    ERROR1046("1046", "Virtual Pay Config Unset!"),
    /**
     * 暂无可用虚拟货币地址
     */
    ERROR1047("1047", "No Address available yet!"),
    /**
     * VIP级别错误
     */
    ERROR1048("1048", "VIP level Error!"),
    /**
     * 提款金额需要大于0
     */
    ERROR1049("1049", "the withdrawal amount needs to be greater than 0!"),
    /**
     * 未知货币
     */
    ERROR1050("1050", "UNKNOWN Currency!"),
    /**
     * 无效游戏
     */
    ERROR1051("1051", "Invaild game!"),
    /**
     * 手机是空的
     */
    ERROR1052("1052", "Mobile is empty!"),
    /**
     * 手机验证码为空
     */
    ERROR1053("1053", "Mobile verify code is empty!"),
    /**
     * 邮件为空
     */
    ERROR1054("1054", "Mail is empty!"),
    /**
     * 邮件验证码为空
     */
    ERROR1055("1055", "Mail verify code is empty!"),
    /**
     * 银行为空
     */
    ERROR1056("1056", "Bank is empty!"),
    /**
     * 推荐代码为空
     */
    ERROR1057("1057", "Referral code is empty!"),
    /**
     * 获取ip错误
     */
    ERROR1058("1058", "Get ip error!"),
    /**
     * 此IP地址上已存在玩家帐户
     */
    ERROR1059("1059", "Player account already exists at this IP address!"),
    /**
     * 正在发送，请稍候
     */
    ERROR1060("1060", "Sending, please wait!"),
    /**
     * 发送频率过高，请稍后再试
     */
    ERROR1061("1061", "Sent too frequently, please try again later!"),
    /**
     * 发送代码错误
     */
    ERROR1062("1062", "send code error!"),
    /**
     * 发送短信代码错误
     */
    ERROR1063("1063", "Send sms code error!"),
    /**
     * 玩家id为空
     */
    ERROR1064("1064", "Player id is empty!"),
    /**
     * 玩家钱包已空
     */
    ERROR1065("1065", "Player wallet is empty!"),
    /**
     * 该游戏不支持转账
     */
    ERROR1066("1066", "This game does not support transfers!"),
    /**
     * 转账失败
     */
    ERROR1067("1067", "Transfer error!"),
    /**
     * 转账金额必须大于等于 1
     */
    ERROR1068("1068", "Transfer amount must be greater than or equal to 1!"),
    /**
     * 正在处理，请稍等
     */
    ERROR1069("1069", "Processing, please wait!"),
    /**
     * 未设置安全密码
     */
    ERROR1070("1070", "no security password set!"),
    /**
     * 安全密码错误
     */
    ERROR1071("1071", "security password wrong!"),
    /**
     * 条件未达成，奖励不可领取
     */
    ERROR1072("1072", "If the conditions are not met, the reward cannot be collected!"),
    /**
     * 登录游戏失败
     */
    ERROR1073("1073", "Login game error!"),
    /**
     * 充值金额不达标
     */
    ERROR1074("1074", "The recharge amount has not been reached!"),
    /**
     * 彩票信息获取失败
     */
    ERROR1075("1075", "Lottery information acquisition failed!"),
    /**
     * 活动不存在
     */
    ERROR1076("1076", "The activity does not exist!"),
    /**
     * 充值次数未达标
     */
    ERROR1077("1077", "Recharge times not meeting the standard!"),
    /**
     * 奖励同ip领取异常
     */
    ERROR1078("1078", "The IP has already claimed the reward!"),
    /**
     * PIX 信息已存在
     */
    ERROR1079("1079", "PIX info already exist!"),
    /**
     * PIX 信息与已绑定信息不符
     */
    ERROR1080("1080", "PIX wrong Or Real Name Wrong!"),
    /**
     * 不在活动时效内
     */
    ERROR1081("1081", "Not within the time limit of the activity!"),
    /**
     * 真实姓名为空
     */
    ERROR1082("1082", "Real name is empty!"),
    /**
     * 充值请求失败
     */
    ERROR1083("1083", "Recharge request failed!"),
    /**
     * 提现请求失败
     */
    ERROR1084("1084", "Withdraw request failed!"),
    /**
     * PIX 提现请求 - 第三方拒绝 回滚玩家余额失败-此时会标记为退还失败
     */
    ERROR1085("1085", "PIX withdraw - Player balance refund failed!"),
    /**
     * 账号长度为6到15且自可为数字字母下划线且必须包含字母
     */
    ERROR1086("1086", "The account length is 6 to 15 and can be numbers, letters, underscores, and must contain letters!"),
    /**
     * 注册密码长度不足或超出
     */
    ERROR1087("1087", "The registration password length is insufficient or exceeds!"),
    /**
     * 测试玩家，不允许该操作
     */
    ERROR1088("1088","Test player, this operation is not allowed"),
    /**
     * 充值金额必须大于
     */
    ERROR1089("1089","The recharge amount must be greater than "),
    /**
     * 充值金额必须小于
     */
    ERROR1090("1090","The recharge amount must be less than "),
    /**
     * 邮箱格式不正确
     */
    ERROR1091("1091","E-mail format is incorrect!"),
    /**
     * CPF格式不正确
     */
    ERROR1092("1092","CPF format is incorrect!"),
    /**
     * 已经签到了
     */
    ERROR1093("1093","Already checked in!"),
    /**
     * 绑定信息错误
     */
    ERROR1094("1094","Binding information error!"),
    /**
     * 还未签到
     */
    ERROR1095("1095","You haven't signed in yet!"),
    /**
     * 提交数量已达限制
     */
    ERROR1096("1096","The submission quantity has reached the limit!"),
    /**
     * 活动奖励参数未配置
     */
    ERROR1097("1097","Activity reward parameters are not configured!"),
    /**
     * 摇奖次数不足
     */
    ERROR1098("1098","Insufficient number of lottery draws!"),
    /**
     * 提现要求已达标无需在摇奖
     */
    ERROR1099("1099","Withdrawal requirements have been met and there is no need to participate in the lottery!"),
    /**
     * 无效签名
     */
    ERROR1101("1101","Invalid signature!"),
    /**
     * 无效签名
     */
    ERROR1102("1102","Please bind your email and mobile phone number!"),
    /**
     * 请绑定个人信息
     */
    ERROR1103("1103","Please bind personal information!"),
    /**
     * 此渠道暂不支持修改银行卡，请联系客服修改
     */
    ERROR1104("1104","This channel does not currently support bank card modification. Please contact customer service to modify it!"),
    /**
     * 未到开放时间，敬请期待
     */
    ERROR1105("1105","Opening time has not yet arrived, please stay tuned!"),
    /**
     * 您已被禁止游戏！
     */
    ERROR1106("1106","You have been banned from the game!!"),
    /**
     * 密码不一致
     */
    ERROR1107("1107","Passwords do not match!"),
    /**
     * 游戏维护中
     */
    ERROR1108("1108", "The game is under maintenance!"),
    /**
     * 通道异常
     */
    ERROR1109("1109", "Channel abnormality!"),
    /**
     * 无效站点
     */
    ERROR1110("1110", "Site invalid!"),
    /**
     * 无效邀请码
     */
    ERROR1111("1111", "Invite code is null!"),
    /**
     * VIP等级不存在
     */
    ERROR1112("1112", "VIP not exist!"),
    /**
     * 15分钟后在尝试登录
     */
    ERROR1113("1113", "Please try to log in again after 15 minutes!"),
    /**
     * 手机号已存在
     */
    ERROR1114("1114", "Mobile number already exists!"),
    /**
     * 超出账户数量
     */
    ERROR1115("1115", "Exceeding the number of accounts!"),
    /**
     * 存在待处理的提现订单，请稍后再试！
     */
    ERROR1116("1116", "There are pending withdrawal orders. Please try again later!"),
    /**
     * 系统错误
     */
    ERROR500("500", "System error!"),
//    /**
//     * 系统维护中，请稍后
//     */
//    ERROR999("999", "The system is under maintenance, please wait!"),
    /**
     * 未登录
     */
    ERROR4011("4011", "Not Login!"),
    /**
     * 登录过期
     */
    ERROR4012("4012", "Login expires!"),
    /**
     * 用户登录信息错误
     */
    ERROR4013("4013", "User Login Info Error!"),
    /**
     * 支付渠道信息未配置
     */
    ERROR4014("4014", "Pay channel info no config!"),
    ;

    public final String errorCode;
    @Getter
    public final String errorMessage;

    ServiceErrorCode(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return this.errorCode;
    }

}
