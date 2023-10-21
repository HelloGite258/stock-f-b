package com.game.business.banner;

import com.YLZ.game.constants.CacheConstant;
import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.business.banner.mapper.BannerChartConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author lw
 * @version 1.0
 * @since 2023-10-01
 */
@Service
public class BannerChartConfigServiceImpl implements BannerChartConfigService {

    @Resource
    private BannerChartConfigMapper bannerChartConfigMapper;

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Override
    @Cacheable(value = CacheConstant.API_BANNER_CONFIG_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<BannerChartConfigOutDto> bannerChartConfigList(Long agentId) {
        return bannerChartConfigMapper.bannerChartConfigList(agentId);
    }
}
