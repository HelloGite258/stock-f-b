package com.game.business.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.business.game.hashGameInfo.HashGameInfoEntity;
import com.game.business.dto.out.QueryGameListOutDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 游戏信息玩家端持久层
 */
@Mapper
public interface HashGameInfoFrontMapper extends BaseMapper<HashGameInfoEntity> {

    List<QueryGameListOutDto> queryHashGameList(String gameCategory);

}
