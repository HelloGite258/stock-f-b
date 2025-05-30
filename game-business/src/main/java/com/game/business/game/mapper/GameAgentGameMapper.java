package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.game.dto.GameOrBrandDtoOut;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;

import java.util.List;

@Mapper
public interface GameAgentGameMapper extends BaseMapper<AgentGameEntity> {

    List<GameBrandOutDto> getBrandList(@Param("agentId") Long agentId);

    List<GameOrBrandDtoOut> getAgentGameList(@Param("agentId") Long agentId,
                                             @Param("categoryId") Integer categoryId,
                                             @Param("brandId") Integer brandId);

    List<GameBrandSelectListOutDto> queryBrandSelectList(@Param("agentId") Long agentId);

    List<GameInfoDto> getBrBrandList(Integer category);

    List<GameInfoDto> getBrBrandTypeList(@Param("playType") String playType,@Param("categoryType") Integer categoryType);

    GameInfoSwitchingEntity queryGameSwitchingInfo(@Param("gameId") String gameId, @Param("gameBrand") Integer gameBrand);

    GameInfoSwitchingEntity queryGameSwitchingInfo2(@Param("gameId") String gameId,
                                                    @Param("gameBrand") Integer gameBrand,
                                                    @Param("agentId") Long agentId);

    Integer getBrBrandCount(Long agentId,Integer category);

    List<GameInfoDto> getBrBrandList2(@Param("agentId") Long agentId,@Param("category")Integer category);

    List<GameInfoDto> getBrBrandTypeList2(@Param("playType") String playType,@Param("agentId") Long agentId);
}
