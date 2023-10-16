package com.game.business.transaction.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.*;

import java.util.List;

public interface TranscationService {

    List<QueryCoinTranscationOpTypeSelectListOutDto> queryCoinTranscationOpTypeSelectList();

    IPage<QueryTranscationCoinLogOutDto> queryCoinTranscationLog(Page<QueryTranscationCoinLogOutDto> page, QueryTranscationCoinLogInDto dto);

    IPage<QueryTranscationDwLogOutDto> queryTranscationDwLog(Page<QueryTranscationDwLogOutDto> page, QueryTranscationDwLogInDto dto);

    QueryDwDetailInfoOutDto queryDwDetailInfo(QueryDwDetailInfoInDto dto);


    IPage<QueryTranscationBetLogOutDto> queryTranscationBetLog(Page<QueryTranscationBetLogOutDto> page, QueryTranscationBetLogInDto dto);

}
