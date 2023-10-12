package com.game.business.banner.mapper;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface BannerChartConfigMapper {
    List<BannerChartConfigOutDto> bannerChartConfigList();
}
