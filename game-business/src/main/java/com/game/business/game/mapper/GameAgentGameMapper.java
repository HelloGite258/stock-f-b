package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;

import java.util.List;

@Mapper
public interface GameAgentGameMapper extends BaseMapper<AgentGameEntity> {

    List<GameBrandOutDto> getBrandList(@Param("agentId") Long agentId,
                                       @Param("categoryId") Integer categoryId);

    List<GameOrBrandDtoOut> getAgentGameList(@Param("agentId") Long agentId,
                                           @Param("categoryId") Integer categoryId,
                                           @Param("brandId") Integer brandId);

    List<GameBrandSelectListOutDto> queryBrandSelectList();
}
