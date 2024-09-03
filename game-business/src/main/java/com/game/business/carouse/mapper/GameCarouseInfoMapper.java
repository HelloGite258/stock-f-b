package com.game.business.carouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.dto.out.InviteDepositRewardDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface GameCarouseInfoMapper extends BaseMapper<BrazilGameCarouseInfo> {

    List<GameCarouseInfoOutDto> gameCarouseInfoList(@Param("agentId")Long agentId);

    BigDecimal queryInvitePlayerTotalDeposit(@Param("playerId") Long playerId,@Param("accumulatedAmount") BigDecimal accumulatedAmount);

    InviteDepositRewardDto queryTotalRewardAmountByCarouse(@Param("carouseType") Integer carouseType, @Param("playerId") Long playerId);

}
