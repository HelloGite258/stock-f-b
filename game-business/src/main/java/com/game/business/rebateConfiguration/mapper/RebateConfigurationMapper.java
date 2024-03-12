package com.game.business.rebateConfiguration.mapper;

import com.game.business.rebateConfiguration.dto.RebateBenefitInfoDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface RebateConfigurationMapper {

    RebateBenefitInfoDto rebateConfigurationReceive(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);

    void rebateConfigurationUpdate(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);
}
