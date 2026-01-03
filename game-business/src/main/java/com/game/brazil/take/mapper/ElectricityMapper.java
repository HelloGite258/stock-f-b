package com.game.brazil.take.mapper;

import com.game.brazil.take.dto.ElectricityOutDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ElectricityMapper {
    List<ElectricityOutDto> selectElectricityOutDtoList(Long seitId,Long agentId);
}
