package com.game.business.activity;

import com.game.business.activity.dto.out.QueryActivityListOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface ActivityService {

    /**
     * 获取首页轮播图链接
     * @return
     */
    List<String> queryGameCarouseList(HttpServletRequest servletRequest);

    /**
     * 获取活动列表
     * @return
     */
    List<QueryActivityListOutDto> queryActityList(HttpServletRequest servletRequest);
}
