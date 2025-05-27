package com.game.brazil.web;

import com.game.brazil.game.dto.HomeGameViewBaseDto;
import com.game.brazil.user.dto.GameBaseSetOutDto;
import com.game.brazil.user.dto.NoticeDto;
import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.VipBottom;
import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;

import java.util.List;
import java.util.Map;

public interface BaseWebConfigService {
    GameBaseSetOutDto getGameBaseSet();

    HomeGameViewBaseDto gameView();

    List<NoticeDto> postGameBaseSet();

    List<VipBottom> getVipBottom();

    /**
     * 获取客服链接
     * @return
     */
    List<CustomerServiceConfiguration> queryCsList();

}
