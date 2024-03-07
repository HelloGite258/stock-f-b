package com.game.business.rebateConfiguration.mapper;

import com.game.business.rebateConfiguration.dto.RebateBenefitInfoDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface RebateConfigurationMapper {

    BigDecimal getRewardMoney(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);

    RebateBenefitInfoDto rebateConfigurationReceive(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);

    void rebateConfigurationUpdate(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);
}
