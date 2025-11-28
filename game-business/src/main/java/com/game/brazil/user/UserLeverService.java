package com.game.brazil.user;

import com.game.brazil.user.dto.*;

import javax.servlet.http.HttpServletRequest;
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
     * @param token
     * @return
     */
    UserLoginOutDto loginByToken(String token);

    String pointsLuck();

    void bindSecurityPwd(UserSecurityPwdInDto userSecurityPwdInDto);

    Object getTakeCard(Integer type);

    /**
     *
     * @param type 1 默认  2全部
     * @return
     */
    Object getTakeUsdtCard(Integer type);

    Boolean putTakeCard(Integer type, String takePassword);

    void postTakeCard(TakeCardAddInDto takeCardAddInDto);

    void postTakeUsdtCard(TakeUsdtCardAddInDto dto);

    List<TakeCardDto> deleteTakeCard(Long id);

    List<TakeUsdtCardDto> updateTakeUsdtCard(Long id);

    UserPersonOutDto getUserPersonData();

    void getUserPersonData(UserPersonInDto userPersonInDto);

    void getUserPersonData(Integer type, UserPersonPutInDto userPersonInDto);

    UserLoginOutDto regis(UserRegisDto dto);

    /**
     * 设置初始进入网站的邀请码-关联ip
     * @param code
     */
    void setRegisIp(String code, HttpServletRequest request);
    void setRegisIpAgentInviteCode(String code, HttpServletRequest request);
    void setRegisIpWorkerInviteCode(String code, HttpServletRequest request);
    /**
     * 查询上级玩家是否掉链接-往上查3级
     * @param playerId
     * @return
     */
    Boolean queryParentIsDropLink(Long playerId,Integer num);

    /**
     * 复充隐藏数据
     * @param parentId
     * @param playerId
     */
    void buildRechargeConfig(Long parentId,Long playerId);
}
