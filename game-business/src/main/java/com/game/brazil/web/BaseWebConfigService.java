package com.game.brazil.web;

import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;
import java.util.Map;

public interface BaseWebConfigService {

    /**
     * 获取客服链接
     * @return
     */
    Map<String,CustomerServiceConfiguration> queryCsList();

}
