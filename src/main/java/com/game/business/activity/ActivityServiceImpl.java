package com.game.business.activity;

import com.game.business.activity.dto.out.QueryActivityListOutDto;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.brazil.area.service.BrazilAgentGameDomainService;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-09-13 18:31
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private BrazilAgentGameDomainService brazilAgentGameDomainService;

    @Override
    public List<String> queryGameCarouseList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }

    @Override
    public List<QueryActivityListOutDto> queryActityList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainService.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }


}
