package com.game.business.game.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.brazil.game.dto.HomeCategoryDto;
import com.game.business.game.dto.GameCategoryOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;

import java.util.List;

@Mapper
public interface GameCategoryGameMapper extends BaseMapper<GameCategoryEntity> {

    List<GameCategoryOutDto> getGameCategoryList(Long agentId);



    List<HomeCategoryDto> getGameCategoryListNew();




}
