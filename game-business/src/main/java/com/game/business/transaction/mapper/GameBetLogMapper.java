package com.game.business.transaction.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.QueryTranscationBetLogInDto;
import com.game.business.transaction.dto.QueryTranscationBetLogOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface GameBetLogMapper {


    /**
     * 查询玩家PG游戏交易明细日志
     * @param page
     * @param dto
     * @return
     */
    IPage<QueryTranscationBetLogOutDto> queryPgBetGameLog(Page<QueryTranscationBetLogOutDto> page,@Param("data") QueryTranscationBetLogInDto dto);

}
