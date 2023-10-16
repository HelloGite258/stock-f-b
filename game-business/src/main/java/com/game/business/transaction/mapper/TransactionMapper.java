package com.game.business.transaction.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.*;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TransactionMapper {


    List<TransactionOutDto> getTransactionOrderHistory(@Param("playerId") Long playerId,
                                                       @Param("payType") Integer payType,
                                                       @Param("page") Integer page,
                                                       @Param("pageSize") Integer pageSize,
                                                       @Param("orderType") Integer orderType);


    /**
     * 查询玩家金币交易明细日志
     * @param page
     * @param dto
     * @return
     */
    IPage<QueryTranscationCoinLogOutDto> queryCoinTranscationLog(Page<QueryTranscationCoinLogOutDto> page,@Param("data") QueryTranscationCoinLogInDto dto);

    /**
     * 查询充提交易数据
     * @param page
     * @param dto
     * @return
     */
    IPage<QueryTranscationDwLogOutDto> queryTranscationDwLog(Page<QueryTranscationDwLogOutDto> page,@Param("data") QueryTranscationDwLogInDto dto);

    /**
     * 金币日志操作类型直接获取字典表
     * @return
     */
    List<QueryCoinTranscationOpTypeSelectListOutDto> queryCoinTranscationOpTypeSelectList();

}
