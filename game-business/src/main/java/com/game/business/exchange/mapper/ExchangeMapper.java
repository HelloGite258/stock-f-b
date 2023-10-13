package com.game.business.exchange.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackageCode;

@Mapper
public interface ExchangeMapper {
    GiftPackageCode exchangeCode(@Param("giftPackageCode") String giftPackageCode);
}
