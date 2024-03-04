package com.game.business.betRebate.mapper;

import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

public interface BetRebateMapper {
    @Select("select ifnull(sum(bet_in_amount),0)-ifnull(sum(bet_in_amount_cancel),0) from game_oc_statistical_bet_day_log where agent_id=#{agentId} and player_id=#{playerId} and sum_date=#{sumDate}")
    BigDecimal getBettingToday(Long agentId, Long playerId, String sumDate);
}
