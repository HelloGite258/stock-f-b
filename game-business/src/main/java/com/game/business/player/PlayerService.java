package com.game.business.player;

import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import com.game.business.player.dto.in.*;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import com.game.utils.login.dto.PlayerLoginInDto;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachVirtualInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface PlayerService {

    /**
     * 校验玩家账号是否重复
     *
     * @param playerAccount 玩家账号
     * @return 是否重复
     */
    Boolean playerAccountValid(String playerAccount);

    /**
     * 玩家注册
     *
     * @param dto 注册信息
     * @param registrationType 注册类型
     */
    PlayerLoginOutDto registerPlayer(RegisterPlayerInDto dto,String registrationType,HttpServletRequest request);

    /**
     * 玩家登录
     *
     * @param dto 登录信息
     * @return 用户登录dto
     */
    PlayerLoginOutDto playerLogin(PlayerLoginInDto dto);



    /**
     * 玩家登录
     *
     * @param dto 登录信息
     * @return 用户登录dto
     */
    PlayerLoginOutDto playerLoginByFastLogin(PlayerLoginInDto dto);


    /**
     * 玩家退出登录
     */
    void playerLoginOut();

    /**
     * 查询玩家基础信息
     *
     * @return 用户基本信息
     */
    PlayerLoginOutDto queryPlayerBaseInfo();

    /**
     * 根据手机号发送验证码
     *
     * @param type  1-玩家注册 2-忘记密码
     * @param phone 手机号
     * @return 是否发送成功
     */
    Integer sendCode(Integer type, String phone);


    /**
     * 获取登录验证码
     *
     * @param id       随机id
     * @param response 网络返回体
     * @throws IOException 返回失败
     */
    void getLoginVerificationCode(String id, HttpServletResponse response) throws IOException;

    /**
     * 玩家账户-银行信息列表
     *
     * @return 银行信息列表
     */
    List<BrazilPlayerAttachBankInfo> getPlayerBankInfoList(String channelType);

    /**
     * 玩家账户-虚拟钱包列表
     *
     * @return 虚拟钱包列表
     */
    List<BrazilPlayerAttachVirtualInfo> getPlayerVirtualInfoList();

    /**
     * 添加账户银行卡
     *
     * @param data 账户银行卡数据
     */
    void addPlayerBankInfo(PlayerAddBankAttachInDto data);

    /**
     * 校验cpf信息是否存在
     * @param cpf
     * @return
     */
    Boolean checkCpfInfo(String cpf);

    /**
     * 添加账户虚拟钱包信息
     *
     * @param data 虚拟钱包信息
     */
    void addPlayerVirtualInfo(PlayerAddVirtualAttachInDto data);

    /**
     * 玩家忘记密码-发送验证码
     *
     * @param dto 发送验证码dto
     */
    void forgetPwdSendVerifyCode(@Param("dto") ForgetPasswordSendVerifyCodeInDto dto);

    /**
     * 玩家忘记密码-验证码验证、修改密码
     *
     * @param dto 验证码验证、修改密码 dto
     */
    void forgetPwdChangePwd(ForgetPasswordInDto dto);

    /**
     * 修改密码
     *
     * @param dto 修改密码dto
     */
    void changePwd(ChangePwdInDto dto);

    /**
     * 绑定支付安全密码
     *
     * @param password 安全密码
     */
    void bindSecurityPwd(String password);

    /**
     * 修改支付安全密码
     *
     * @param dto 修改支付安全密码dto
     */
    void changeSecurityPwd(ChangePwdInDto dto);

    CoinPlayerComputeDto getPlayerValidBetDataToDay();

    void bindingPlayerInfo(PlayerBindInDto playerBindInDto);

    /**
     * 修改改银行卡信息
     *
     * @param data 修改改银行卡信息data
     */
    void revisePlayerBankInfo(PlayerReviseBankAttachInDto data);

    /**
     * 解决玩家丢失邀请码问题，后端通过redis缓存记录第一次进入的邀请码
     * redis有效期为30min
     * @param code
     * @param request
     */
    void setRegisterPlayerInitReferralCode(String code, HttpServletRequest request);

    /**
     * 获取vip成长值配置
     * @return
     */
    Integer getVipUpgrade();
}
