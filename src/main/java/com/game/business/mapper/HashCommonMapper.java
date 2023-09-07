package com.game.business.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.dto.in.PlayerTrscationRecordsInDto;
import com.game.business.dto.in.QueryHashGameLogInDto;
import com.game.business.dto.in.QueryLotterGameLogInDto;
import com.game.business.dto.in.QueryReferralDetailInDto;
import com.game.business.dto.out.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface HashCommonMapper {

    IPage<PlayerTrscationRecordsOutDto> queryPlayerTransactionRecords(Page<PlayerTrscationRecordsOutDto> page, @Param("data") PlayerTrscationRecordsInDto dto);

    IPage<QueryLotterGameLogOutDto> queryLotteryGameLog(Page<QueryLotterGameLogOutDto> page,@Param("data") QueryLotterGameLogInDto dto);

    IPage<QueryHashGameLogOutDto> queryHashGameLog(Page<QueryHashGameLogOutDto> page,@Param("data") QueryHashGameLogInDto dto);

    IPage<QueryLotteryHistoryListOutDto> queryLotteryHistory(Page<QueryLotteryHistoryListOutDto> page);

    QueryReferralAmountDetailOutDto queryReferralAmountDetail(Integer playerId);

    BigDecimal queryWaitReferralAmountForUpdate(Integer playerId);

    List<QueryReferralDetailOutDto> queryReferralDetail(@Param("data")QueryReferralDetailInDto inDto);

}
