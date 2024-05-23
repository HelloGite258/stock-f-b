package com.game.business.bettingOnWheels.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.freeSpins.dto.FreeRecordOutDto;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface BettingOnWheelsMapper {
    @Select("select ifnull(sum(bet_in_count),0) from game_oc_betting_on_wheels_day_log where agent_id=#{agentId} and player_id=#{playerId} and sum_date=#{startTime}")
    Integer dayBettingRecordsLog(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("startTime") String startTime);

    @Select("select ifnull(sum(draws_number),0) from game_oc_betting_on_wheels where agent_id=#{agentId} and player_id=#{playerId} and receive_date=#{receiveDate}")
    Integer getBettingRecordsLog(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("receiveDate") String receiveDate);

    @Select("select reward_type from game_oc_betting_on_wheels where agent_id=#{agentId} and player_id=#{playerId} and receive_date=#{receiveDate}")
    Integer getBettingRewardType(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("receiveDate") String receiveDate);

    @Insert("insert into game_oc_betting_on_wheels(agent_id,player_id,draws_number,reward_type,receive_date) values (#{agentId},#{playerId},#{drawsNumber},#{rewardType},#{receiveDate})" +
            "on duplicate key update draws_number=ifnull(draws_number,0)+#{drawsNumber},reward_type=#{rewardType}")
    Integer setBettingRecordsLog(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("drawsNumber") Integer drawsNumber, @Param("rewardType") Integer rewardType, @Param("receiveDate") String receiveDate);

    @Update("update game_oc_betting_on_wheels set draws_number=ifnull(draws_number,0) - 1 where  agent_id=#{agentId} and player_id=#{playerId} and receive_date=#{receiveDate}")
    void updateBettingRecordsLog(@Param("agentId") Long agentId, @Param("playerId") Long playerId, @Param("receiveDate") String receiveDate);

    IPage<FreeRecordOutDto> getLotteryRecord(Page<FreeRecordOutDto> objectPage, Long agentId, Long playerId);

    @Insert("insert into game_oc_betting_on_wheels_log(agent_id,player_id,player_account,required_amount,reward_type,lottery_time) " +
            "values (#{agentId},#{playerId},#{playerAccount},#{requiredAmount},#{rewardType},#{lotteryTime})")
    void setPlayerDrawsNumber(@Param("agentId") Long agentId,
                              @Param("playerId") Long playerId,
                              @Param("playerAccount") String playerAccount,
                              @Param("requiredAmount") BigDecimal requiredAmount,
                              @Param("rewardType") Integer rewardType,
                              @Param("lotteryTime") LocalDateTime lotteryTime);
}
