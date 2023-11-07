package com.game.business.player;

import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import com.game.business.player.dto.in.*;
import com.game.business.player.dto.out.PlayerLoginOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachVirtualInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface PlayerService {

    /**
     * 校验玩家账号是否重复
     * @param playerAccount
     * @param request
     * @return
     */
    Boolean playerAccountVaild(String playerAccount, HttpServletRequest request);

    /**
     * 玩家注册
     *
     * @param dto 注册信息
     */
    void registerPlayer(RegisterPlayerInDto dto,HttpServletRequest servletRequest);

    /**
     * 玩家登录
     *
     * @param dto 登录信息
     * @return 用户登录dto
     */
    PlayerLoginOutDto playerLogin(PlayerLoginInDto dto);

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
     * @param type 1-玩家注册 2-忘记密码
     * @param phone
     * @return
     */
    Integer sendCode(Integer type,String phone);


    /**
     * 获取登录验证码
     * @param id
     * @param response
     * @throws IOException
     */
    void getLoginVerificationCode(String id, HttpServletResponse response) throws IOException;

    /**
     * 玩家账户-银行信息列表
     * @return
     */
    List<BrazilPlayerAttachBankInfo> getPlayerBankInfoList();

    /**
     * 玩家账户-虚拟钱包列表
     * @return
     */
    List<BrazilPlayerAttachVirtualInfo> getPlayerVirtualInfoList();

    /**
     * 添加账户银行卡
     * @param data
     */
    void addPlayerBankInfo(PlayerAddBankAttachInDto data);

    /**
     * 添加账户虚拟钱包信息
     * @param data
     */
    void addPlayerVirtualInfo(PlayerAddVirtualAttachInDto data);

    /**
     * 玩家忘记密码-发送验证码
     * @param dto
     * @param servletRequest
     */
    void forgetPwdSendVerifyCode(ForgetPasswordSendVerifyCodeInDto dto, HttpServletRequest servletRequest);
    /**
     * 玩家忘记密码-验证码验证、修改密码
     * @param dto
     * @param servletRequest
     */
    void forgetPwdChangePwd(ForgetPasswordInDto dto,HttpServletRequest servletRequest);

    /**
     * 修改密码
     * @param dto
     */
    void changePwd(ChangePwdInDto dto);

    /**
     * 绑定支付安全密码
     * @param password
     */
    void bindSecurityPwd(String password);
    /**
     * 修改支付安全密码
     * @param dto
     */
    void changeSecurityPwd(ChangePwdInDto dto);

    CoinPlayerComputeDto getPlayerValidBetDataToDay();

}
