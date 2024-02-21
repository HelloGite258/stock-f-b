package com.game.business.exchange.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.exchange.dto.in.QueryExchangeGiftListInDto;
import com.game.business.exchange.dto.out.QueryExchangeGiftListOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackageCode;

@Mapper
public interface ExchangeMapper {

    IPage<QueryExchangeGiftListOutDto> queryExchangeList(Page<QueryExchangeGiftListOutDto> page,@Param("data") QueryExchangeGiftListInDto dto);
}
