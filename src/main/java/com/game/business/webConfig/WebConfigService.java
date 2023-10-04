package com.game.business.webConfig;

import com.game.business.webConfig.dto.out.WebConfigOutDto;

import java.util.List;

public interface WebConfigService {
    List<WebConfigOutDto> webConfigList();
}
