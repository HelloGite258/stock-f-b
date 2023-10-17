package com.game.business.player;

import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.business.player.dto.in.RegisterPlayerInDto;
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
     * @param phone
     * @return
     */
    Integer sendCode(Integer type,String phone);

    void getLoginVerificationCode(String id, HttpServletResponse response) throws IOException;

    List<BrazilPlayerAttachBankInfo> getPlayerBankInfoList();

    List<BrazilPlayerAttachVirtualInfo> getPlayerVirtualInfoList();

    void addPlayerBankInfo(BrazilPlayerAttachBankInfo bankInfo);

    void addPlayerVirtualInfo(BrazilPlayerAttachVirtualInfo virtualInfo);
}
