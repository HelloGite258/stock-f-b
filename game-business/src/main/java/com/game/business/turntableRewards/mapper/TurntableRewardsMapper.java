package com.game.business.turntableRewards.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.turntableRewards.dto.LotteryRecordOutDto;
import com.game.business.turntableRewards.dto.TurntableRewardsOutDto;
import com.game.business.turntableRewards.dto.WinningRecordOutDto;
import com.game.business.turntableRewards.entity.TurntableRewards;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.math.BigDecimal;

/**
 * @author 13676
 * @date 2023/12/26
 */
@Mapper
public interface TurntableRewardsMapper {
    TurntableRewardsOutDto getShakeNumber(@Param("playerId") Long playerId, @Param("agentId") Long agentId);

    void getShake(TurntableRewards turntableRewards);

    TurntableRewards getTurntableRewards(@Param("playerId") Long playerId, @Param("agentId") Long agentId);

    void getTurntableRewardsUpdate(@Param("id") Long id,
                                   @Param("winningAmount") BigDecimal winningAmount,
                                   @Param("complianceStatus") Boolean complianceStatus,
                                   @Param("withdrawalTimeLimit") Integer withdrawalTimeLimit);

    void updateById(@Param("id") Long id);

    void getLotteryRecordAdd(@Param("playerId") Long playerId,
                             @Param("agentId") Long agentId,
                             @Param("winningAmount") BigDecimal winningAmount,
                             @Param("id") Long id,
                             @Param("lotteryType") Integer lotteryType,
                             @Param("playerAccount") String playerAccount);

    IPage<LotteryRecordOutDto> getLotteryRecord(Page<LotteryRecordOutDto> lotteryRecordOutDtoPage, @Param("playerId") Long playerId, @Param("agentId") Long agentId);

    IPage<WinningRecordOutDto> getWinningRecord(Page<WinningRecordOutDto> page, @Param("agentId") Long agentId, @Param("limit") Long limit);

}
