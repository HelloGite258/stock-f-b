package com.game.business.webConfig;

import com.YLZ.game.constants.CacheConstant;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.business.webConfig.mapper.WebConfigMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebConfigServiceImpl implements WebConfigService{

    @Resource
    private WebConfigMapper webConfigMapper;


    @Override
    @Cacheable(value = CacheConstant.API_WEB_CONFIG_CACHE,key="#agentId",unless = "#result != null and #result.size()==0 " )
    public Map<String,WebConfigOutDto> webConfigList(Long agentId) {
        List<WebConfigOutDto> list=webConfigMapper.webConfigList(agentId);
        Map<String,WebConfigOutDto> map=new HashMap<>();
        list.forEach(item->{
            map.put(item.getKey(),item);
        });
        return map;
    }
}
