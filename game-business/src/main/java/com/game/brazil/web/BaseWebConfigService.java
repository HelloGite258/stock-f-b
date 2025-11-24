package com.game.brazil.web;

import com.game.brazil.game.dto.HomeGameViewBaseDto;
import com.game.brazil.game.dto.HomeGameViewBaseDto2;
import com.game.brazil.user.dto.GameBaseSetOutDto;
import com.game.brazil.user.dto.NoticeDto;
import com.game.brazil.user.dto.VipBottom;
import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;

import java.util.List;
import java.util.Map;

public interface BaseWebConfigService {
    GameBaseSetOutDto getGameBaseSet();

    HomeGameViewBaseDto gameView(Long siteId);

    HomeGameViewBaseDto2 gameView2();

    //用于后台生成配置
    HomeGameViewBaseDto gameViewByOffice(Long siteId);

    List<NoticeDto> postGameBaseSet();

    List<VipBottom> getVipBottom();

    /**
     * 获取客服链接
     * @return
     */
    Map<String,CustomerServiceConfiguration> queryCsList();

}
