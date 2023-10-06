package com.game.business.carouse;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.system.brazil.agentDomainName.mapper.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Service
public class GameCarouseInfoServiceImpl implements GameCarouseInfoService {

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Override
    public List<GameCarouseInfoOutDto> gameCarouseInfoList(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        List<GameCarouseInfoOutDto> gameCarouseInfoOutDtoList = gameCarouseInfoMapper.gameCarouseInfoList(agentInfo.getId());
        return gameCarouseInfoOutDtoList;
    }

    @Override
    public GameCarouseInfoOutDto gameCarouseInfoById(Long id) {
        return gameCarouseInfoMapper.gameCarouseInfoById(id);
    }
}
