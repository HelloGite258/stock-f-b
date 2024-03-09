package com.game.business.freeSpins.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.freeSpins.dto.FreeRecordOutDto;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface FreeSpinsMapper {
    @Select("select next_lottery_time from game_oc_free_turntable_log where player_id=#{playerId} order by lottery_time desc limit 1")
    LocalDateTime getPlayerDrawsNumber(Long playerId);

    @Insert("insert into game_oc_free_turntable_log(agent_id,player_id,player_account,required_amount,reward_type,next_lottery_time,lottery_time) " +
            "values (#{agentId},#{playerId},#{playerAccount},#{requiredAmount},#{rewardType},#{nextLotteryTime},#{lotteryTime})")
    void setPlayerDrawsNumber(@Param("agentId") Long agentId,
                              @Param("playerId") Long playerId,
                              @Param("playerAccount") String playerAccount,
                              @Param("requiredAmount") BigDecimal requiredAmount,
                              @Param("rewardType") Integer rewardType,
                              @Param("nextLotteryTime") LocalDateTime nextLotteryTime,
                              @Param("lotteryTime") LocalDateTime lotteryTime);

    IPage<FreeRecordOutDto> getLotteryRecord(Page<FreeRecordOutDto> objectPage, @Param("agentId") Long agentId, @Param("playerId") Long playerId);
}
