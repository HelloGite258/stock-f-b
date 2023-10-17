package com.game.business.banner.mapper;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BannerChartConfigMapper {
    List<BannerChartConfigOutDto> bannerChartConfigList(@Param("agentId") Long agentId);
}
