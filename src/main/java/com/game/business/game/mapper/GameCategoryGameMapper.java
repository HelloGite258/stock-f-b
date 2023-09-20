package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.brazil.game.entity.GameCategoryEntity;

import java.util.List;

@Mapper
public interface GameCategoryGameMapper extends BaseMapper<GameCategoryEntity> {

    List<GameCategoryEntity> getGameCategoryList(Long agentId);

}
