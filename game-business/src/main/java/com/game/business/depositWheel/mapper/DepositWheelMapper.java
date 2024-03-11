package com.game.business.depositWheel.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.depositWheel.dto.out.DepositRecordOutDto;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface DepositWheelMapper {
    @Insert("insert into game_oc_deposit_wheel_log(agent_id,player_id,player_account,required_amount,reward_type,lottery_time) " +
            "values (#{agentId},#{playerId},#{playerAccount},#{requiredAmount},#{rewardType},now())")
    void setPlayerDrawsNumber(@Param("agentId") Long agentId,
                              @Param("playerId") Long playerId,
                              @Param("playerAccount") String playerAccount,
                              @Param("requiredAmount") BigDecimal requiredAmount,
                              @Param("rewardType") Integer rewardType);

    @Select("select order_number from game_oc_deposit_wheel " +
            "where agent_id=#{agentId} and player_id=#{playerId} and activity_type=#{activityType} limit 1")
    Integer getPlayerOrderNumber(@Param("agentId") Long agentId,
                                 @Param("playerId") Long playerId,
                                 @Param("activityType") Integer activityType);

    @Update("update game_oc_deposit_wheel set order_number = ifnull(order_number,0) -1 " +
            "where agent_id=#{agentId} and player_id=#{playerId} and activity_type=#{activityType} limit 1")
    void setPlayerOrderNumber(@Param("agentId") Long agentId,
                                 @Param("playerId") Long playerId,
                                 @Param("activityType") Integer activityType);

    IPage<DepositRecordOutDto> getLotteryRecord(Page<DepositRecordOutDto> objectPage, @Param("agentId") Long agentId, @Param("playerId") Long playerId);
}
