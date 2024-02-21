package com.game.business.game.mapper;

import com.YLZ.game.entity.brazil.GameCategoryEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.business.game.dto.GameCategoryOutDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface GameCategoryGameMapper extends BaseMapper<GameCategoryEntity> {

    List<GameCategoryOutDto> getGameCategoryList(Long agentId,Boolean isOld);

}
