package com.game.business.deposit.mapper;

import com.game.business.deposit.dto.DepositOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DepositMapper {

    List<DepositOutDto> getDepositOrderHistory(@Param("playerId") String playerId, @Param("page") Integer page, @Param("pageSize") Integer pageSize);
}
