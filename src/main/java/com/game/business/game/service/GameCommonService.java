package com.game.business.game.service;

import com.game.business.dto.CustomerListOutDto;
import com.game.business.dto.in.PlayerLoginInDto;
import com.game.business.dto.out.PlayerLoginOutDto;
import com.game.business.dto.out.QueryActityListOutDto;
import org.jeecg.modules.system.dto.RegisterPlayerInDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface GameCommonService {

    /**
     * 玩家注册
     * @param dto
     */
    void registerPlayer(RegisterPlayerInDto dto, HttpServletRequest servletRequest);

    /**
     * 玩家登录
     *
     * @param dto
     * @return
     */
    PlayerLoginOutDto playerLogin(PlayerLoginInDto dto, HttpServletRequest servletRequest);


    /**
     * 玩家退出登录
     *
     * @param servletRequest
     */
    void playerLoginOut(HttpServletRequest servletRequest);

    /**
     * 查询玩家基础信息
     *
     * @param servletRequest
     * @return
     */
    PlayerLoginOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest);


    /**
     * 获取客服配置
     * @return
     */
    List<CustomerListOutDto> getCustomerServiceContactInformation(HttpServletRequest servletRequest);

    /**
     * 获取首页轮播图链接
     * @return
     */
    List<String> queryGameCarouseList(HttpServletRequest servletRequest);

    /**
     * 获取活动列表
     * @return
     */
    List<QueryActityListOutDto> queryActityList(HttpServletRequest servletRequest);
}
