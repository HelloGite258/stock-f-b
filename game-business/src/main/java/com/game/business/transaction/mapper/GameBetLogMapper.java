package com.game.business.transaction.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.QueryTranscationBetLogInDto;
import com.game.business.transaction.dto.QueryTranscationBetLogOutDto;
import com.game.business.transaction.dto.QueryTranscationBetStatic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameBetLogMapper {


    /**
     * 查询玩家PG游戏交易明细日志
     * @param page
     * @param dto
     * @return
     */
    IPage<QueryTranscationBetLogOutDto> queryBetGameLog(Page<QueryTranscationBetLogOutDto> page,@Param("data") QueryTranscationBetLogInDto dto);

    List<QueryTranscationBetStatic> queryTranscationBetStatic(@Param("data") QueryTranscationBetLogInDto dto);

}
