package com.game.brazil.user.info;

import com.game.brazil.user.dto.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/6
 */
public interface UserLeverService {

    UserInfo getGameUser();

    UserLoginOutDto login(UserLoginDto dto);

    /**
     * 后台token快捷登录
     *
     * @param token
     * @return
     */
    UserLoginOutDto loginByToken(String token);


    void bindSecurityPwd(UserSecurityPwdInDto userSecurityPwdInDto);

    Object getTakeCard(Integer type);

    /**
     *
     * @param type 1 默认  2全部
     * @return
     */
    Object getTakeUSDTCard(Integer type);

    Boolean putTakeCard(String takePassword);

    void postTakeCard(TakeCardAddInDto takeCardAddInDto);

    void postTakeUSDTCard(TakeUsdtCardAddInDto dto);

    List<TakeCardDto> deleteTakeCard(Long id);

    List<TakeUSDTCardDto> updateTakeUsdtCard(Long id);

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

    BigDecimal lockWithdrawAmount();

    List<VirtualPayOutDto> cardProtocolType();
}
