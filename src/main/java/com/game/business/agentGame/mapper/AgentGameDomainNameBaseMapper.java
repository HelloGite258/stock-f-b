package com.game.business.agentGame.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;

@Mapper
public interface AgentGameDomainNameBaseMapper {
    AgentInfo queryAgentInfoByDomain(@Param("domainName") String domainName);
}
