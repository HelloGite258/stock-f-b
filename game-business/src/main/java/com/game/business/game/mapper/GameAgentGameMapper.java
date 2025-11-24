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

    /**
     * 根据品牌id，分类ID 查询热门游戏列表
     *
     * @param brandId  品牌id
     * @param category 分类ID
     * @return
     */
    List<GameInfoDto> getBrBrandList(@Param("brandId") Integer brandId,
                                     @Param("category") Integer category);

    /**
     * 根据站点ID,品牌id，分类ID 查询热门游戏列表
     *
     * @param agentId  站点id
     * @param brandId  品牌id
     * @param category 分类ID
     * @return
     */
    List<GameInfoDto> getBrBrandList2(@Param("agentId") Long agentId,
                                      @Param("brandId") Integer brandId,
                                      @Param("category") Integer category);

    /**
     * 根据品牌名称，分类ID 查询游戏列表
     *
     * @param playType     品牌名称
     * @param categoryType 分类ID
     * @return 游戏列表
     */
    List<GameInfoDto> getBrBrandTypeList(@Param("playType") String playType,
                                         @Param("categoryType") Integer categoryType);

    /**
     * 根据品牌名称，分类ID,站点Id 查询游戏列表
     *
     * @param playType     品牌名称
     * @param categoryType 分类ID
     * @param agentId      站点Id
     * @return 游戏列表
     */
    List<GameInfoDto> getBrBrandTypeList2(@Param("playType") String playType,
                                          @Param("categoryType") Integer categoryType,
                                          @Param("agentId") Long agentId);

    GameInfoSwitchingEntity queryGameSwitchingInfo(@Param("gameId") String gameId,
                                                   @Param("gameBrand") Integer gameBrand);

    GameInfoSwitchingEntity queryGameSwitchingInfo2(@Param("gameId") String gameId,
                                                    @Param("gameBrand") Integer gameBrand,
                                                    @Param("agentId") Long agentId);

    Integer getBrBrandCount(Long agentId,
                            Integer category);


    List<GameInfoDto> getBrBrandTypeList3(@Param("brandId") Integer brandId,
                                          @Param("categoryId") Integer categoryId,
                                          @Param("agentId") Long agentId);

    List<GameInfoDto> getBrBrandTypeList4(@Param("brandId") Integer brandId,
                                          @Param("categoryId") Integer categoryId);

}
