package com.game.business.carouse.mapper;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameCarouseInfoMapper {

    List<GameCarouseInfoOutDto> gameCarouseInfoList(@Param("id")Long id);

    GameCarouseInfoOutDto gameCarouseInfoById(@Param("id")Long id);
}
