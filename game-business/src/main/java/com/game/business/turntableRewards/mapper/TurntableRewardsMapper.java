package com.game.business.turntableRewards.mapper;

import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
import com.game.business.turntableRewards.entity.TurntableRewards;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Mapper
public interface TurntableRewardsMapper {
    TurntableRewardsOutDto getShakeNumber(@Param("playerId") Long playerId, @Param("agentId") Long agentId);

    void getShake(@Param("playerId") Long playerId, @Param("agentId") Long agentId,
                  @Param("winningAmount") BigDecimal winningAmount,
                  @Param("invitationTimeLimit") Integer invitationTimeLimit,
                  @Param("withdrawalTimeLimit") Integer withdrawalTimeLimit,
                  @Param("freeFrequency") int freeFrequency,
                  @Param("rewardMoney") BigDecimal rewardMoney,
                  @Param("mumNumber") Integer mumNumber,
                  @Param("betAmountLimit") BigDecimal betAmountLimit);

    TurntableRewards getTurntableRewards(@Param("playerId") Long playerId, @Param("agentId") Long agentId);

    void getTurntableRewardsUpdate(@Param("id") Long id,
                                   @Param("winningAmount") BigDecimal winningAmount,
                                   @Param("complianceStatus") Boolean complianceStatus,
                                   @Param("withdrawalTimeLimit") Integer withdrawalTimeLimit);

    void updateById(@Param("id") Long id);
}
