package com.game.business.webConfig;

import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.business.webConfig.dto.out.WebNavigationButtonInfoOutDto;

import java.util.List;
import java.util.Map;

public interface WebConfigService {
    Map<String,WebConfigOutDto> webConfigList(Long agentId);

    List<WebNavigationButtonInfoOutDto> queryWebNavigationButtonInfo();
}
