package com.game.brazil.take.mapper;

import com.game.brazil.take.dto.ChargingOrderOutDto;
import com.game.brazil.take.dto.ElectricityDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ElectricityMapper {
    List<ElectricityDto> selectElectricityOutDtoList(Long siteId, Long agentId);

    ElectricityDto selectById(Long id, Long siteId, Long agentId);

    void updateById(Long id);

    ChargingOrderOutDto chargingOrder(Long playerId, String startTime, String endTime);
}
