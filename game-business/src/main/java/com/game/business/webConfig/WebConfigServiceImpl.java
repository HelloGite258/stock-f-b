package com.game.business.webConfig;

import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.business.webConfig.mapper.WebConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class WebConfigServiceImpl implements WebConfigService{

    @Resource
    private WebConfigMapper webConfigMapper;


    @Override
    public List<WebConfigOutDto> webConfigList() {
        return webConfigMapper.webConfigList();
    }
}
