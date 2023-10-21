package com.game.enums;

public enum ServiceErrorCode {

    //无效请求
    ERROR1001("1001", "Invaild request!"),
    //余额不足
    ERROR1002("1002", "Insufficient balance!"),
    //非奖励电子邮件
    ERROR1003("1003", "Non reward emails cannot be claimed!"),
    //奖励已领取
    ERROR1004("1004", "Reward has been claimed!"),
    //代理信息错误
    ERROR1005("1005", "Agent Info error!"),
    //未登录
    ERROR1006("1006", "Not Login!"),
    //登录过期
    ERROR1007("1007", "Login expires!"),
    //玩家帐户为空
    ERROR1008("1008", "Player account is empty!"),
    //手机验证失败
    ERROR1009("1009", "Verify phone fail!"),
    //暂不支持邮箱验证
    ERROR2000("2000", "Email verification is not supported yet!"),
    //银行账户已存在
    ERROR2001("2001", "Bank account already exists!"),
    //推荐码无效
    ERROR2002("2002", "The referral code is invalid!"),
    //验证码已过期
    ERROR2003("2003", "code expired!"),
    //验证码错误
    ERROR2004("2004", "code wrong!"),
    //用户名或密码不正确
    ERROR2005("2005", "Username Or Password Is Incorrect!"),
    //此帐户已存在
    ERROR2006("2006", "This account already exists!"),
    //帐户仅支持大写或小写英文、数字和下划线
    ERROR2007("2007", "Account only support uppercase or lowercase English, numbers, and underscores!"),
    //类型错误
    ERROR2008("2008", "Type error!"),
    //银行信息已存在
    ERROR2009("2009", "Bank Info already exist!"),
    //虚拟地址已存在
    ERROR3000("3000", "Virtual address already exist!"),
    //用户不存在
    ERROR3001("3001", "Player is not exist!"),
    //手机号不正确
    ERROR3002("3002", "Phone number is incorrect!"),
    //邮件地址不正确
    ERROR3003("3003", "Mail address is incorrect!"),
    //手机验证错误
    ERROR3004("3004", "Mobile phone number verification failed!"),
    //未知类型
    ERROR3005("3005", "Unknow type!"),
    //订单不存在
    ERROR3006("3006", "Order is not exist!"),
    //参数传输类型错误
    ERROR3007("3007", "Wrong parameter transfer type!"),
    //未知游戏
    ERROR3008("3008", "Unknow game!"),
    //用户登录信息错误
    ERROR3009("3009", "User Login Info Error!"),
    ;

    public final String errorCode;
    public final String errorMessage;


    private ServiceErrorCode(String errorCode, String errorMessage){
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
