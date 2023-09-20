package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.brazil.game.dto.in.AgentGameQueryInDto;
import org.jeecg.modules.brazil.game.entity.AgentGameEntity;

import java.util.List;

@Mapper
public interface AgentGameGameMapper extends BaseMapper<AgentGameEntity> {
    List<AgentGameEntity> getAgentGameList(@Param("agentId") Long agentId,
                                           @Param("categoryId") Integer categoryId);

}
