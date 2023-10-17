package com.game.business.webConfig;

import com.game.business.webConfig.dto.out.WebConfigOutDto;

import java.util.List;
import java.util.Map;

public interface WebConfigService {
    Map<String,Object> webConfigList(Long agentId);
}
