package com.game.business.transaction.mapper;

import com.game.business.transaction.dto.TransactionOutDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TransactionMapper {


    List<TransactionOutDto> getTransactionOrderHistory(@Param("playerId") Long playerId,
                                                       @Param("payType") Integer payType,
                                                       @Param("page") Integer page,
                                                       @Param("pageSize") Integer pageSize,
                                                       @Param("orderType") Integer orderType);

}
