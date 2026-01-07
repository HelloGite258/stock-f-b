package com.game.brazil.take.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.brazil.take.dto.ChargingOrderInfoOutDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TakeOrderMapper {
    IPage<OrderHistoryOutDto> selectPage(IPage<OrderHistoryOutDto> page, Long playerId,
                                         Integer orderType,
                                         Integer operateStatus);

    IPage<OrderHistoryOutDto> chargingOrderList(IPage<ChargingOrderInfoOutDto> page,
                                                Integer orderStatus,
                                                Long playerId);
}
