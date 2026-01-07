package com.game.brazil.user.info;

import com.game.brazil.user.dto.*;

import javax.servlet.http.HttpServletRequest;

public interface UserInfoService {

    UserLoginOutDto login(UserLoginDto dto);

    /**
     * 后台token快捷登录
     *
     * @param token
     * @return
     */
    UserLoginOutDto loginByToken(String token);


    void bindSecurityPwd(UserSecurityPwdInDto userSecurityPwdInDto);

    void postTakeCard(TakeCardAddInDto takeCardAddInDto);

    void postTakeUSDTCard(TakeUsdtCardAddInDto dto);

    void getUserPersonData(UserPersonInDto userPersonInDto);

    void getUserPersonData(UserPersonPutInDto userPersonInDto);

    UserLoginOutDto regis(UserRegisDto dto);

    /**
     * 设置初始进入网站的邀请码-关联ip
     *
     * @param code
     */
    void setRegisIp(String code, HttpServletRequest request);

    void setRegisIpAgentInviteCode(String code, HttpServletRequest request);
}
