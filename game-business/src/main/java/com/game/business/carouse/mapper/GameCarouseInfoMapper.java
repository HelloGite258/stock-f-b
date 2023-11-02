package com.game.business.carouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;

import java.util.List;

@Mapper
public interface GameCarouseInfoMapper extends BaseMapper<BrazilGameCarouseInfo> {

    List<GameCarouseInfoOutDto> gameCarouseInfoList(@Param("agentId")Long agentId);

}
