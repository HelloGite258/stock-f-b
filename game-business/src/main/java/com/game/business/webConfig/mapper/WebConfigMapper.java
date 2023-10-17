package com.game.business.webConfig.mapper;

import com.game.business.webConfig.dto.out.WebConfigOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WebConfigMapper {
    List<WebConfigOutDto> webConfigList(@Param("agentId") Long agentId);
}
