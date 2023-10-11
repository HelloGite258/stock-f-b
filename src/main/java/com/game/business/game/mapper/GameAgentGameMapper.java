package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;

import java.util.List;

@Mapper
public interface GameAgentGameMapper extends BaseMapper<AgentGameEntity> {
    List<AgentGameEntity> getAgentGameList(@Param("agentId") Long agentId,
                                           @Param("categoryId") Integer categoryId);

}
