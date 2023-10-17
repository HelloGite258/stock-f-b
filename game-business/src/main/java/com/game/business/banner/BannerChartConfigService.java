package com.game.business.banner;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface BannerChartConfigService {
    List<BannerChartConfigOutDto> bannerChartConfigList(HttpServletRequest request);
}
