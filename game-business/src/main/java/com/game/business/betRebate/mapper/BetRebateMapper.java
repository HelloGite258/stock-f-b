package com.game.business.betRebate.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

@Mapper
public interface BetRebateMapper {
    @Select("select ifnull(sum(bet_in_amount),0)-ifnull(sum(bet_in_amount_cancel),0) from game_oc_statistical_bet_day_log where agent_id=#{agentId} and player_id=#{playerId} and sum_date=#{sumDate}")
    BigDecimal getBettingToday(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("sumDate") String sumDate);
}
