package com.game.business.banner;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.business.banner.mapper.BannerChartConfigMapper;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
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
    public List<BannerChartConfigOutDto> bannerChartConfigList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return bannerChartConfigMapper.bannerChartConfigList(agentInfo.getId());
    }
}
