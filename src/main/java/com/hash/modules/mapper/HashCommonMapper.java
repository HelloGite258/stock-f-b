package com.hash.modules.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hash.modules.dto.in.PlayerTrscationRecordsInDto;
import com.hash.modules.dto.in.QueryHashGameLogInDto;
import com.hash.modules.dto.in.QueryLotterGameLogInDto;
import com.hash.modules.dto.in.QueryReferralDetailInDto;
import com.hash.modules.dto.out.*;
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
