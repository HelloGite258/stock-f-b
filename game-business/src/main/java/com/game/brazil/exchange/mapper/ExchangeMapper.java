package com.game.brazil.exchange.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.exchange.dto.in.QueryExchangeGiftListInDto;
import com.game.brazil.exchange.dto.out.QueryExchangeGiftListOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ExchangeMapper {

    IPage<QueryExchangeGiftListOutDto> queryExchangeList(Page<QueryExchangeGiftListOutDto> page,@Param("data") QueryExchangeGiftListInDto dto);
}
