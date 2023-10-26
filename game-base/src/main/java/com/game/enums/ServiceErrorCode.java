package com.game.enums;

public enum ServiceErrorCode {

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
     * 帐户仅支持大写或小写英文、数字和下划线
     */
    ERROR1015("1015", "Account only support uppercase or lowercase English, numbers, and underscores!"),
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
     * 用户登录信息错误
     */
    ERROR4013("401", "User Login Info Error!"),
    /**
     * 未登录
     */
    ERROR4011("401", "Not Login!"),
    /**
     * 登录过期
     */
    ERROR4012("401", "Login expires!"),
    ;

    public final String errorCode;
    public final String errorMessage;

    ServiceErrorCode(String errorCode, String errorMessage){
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString(){
        return this.errorCode;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }
}
