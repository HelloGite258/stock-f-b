package com.game.business.coinLog.mapper;

import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface CoinLogMapper {

    CoinPlayerComputeDto getPlayerValidCountSum(@Param("playerId") Long playerId, @Param("data") LocalDate data);

}
