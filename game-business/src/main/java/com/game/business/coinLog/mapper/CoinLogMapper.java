package com.game.business.coinLog.mapper;

import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

@Mapper
public interface CoinLogMapper {

    CoinPlayerComputeDto getPlayerValidCountSum(Long playerId, LocalDate data);

}
