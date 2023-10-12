package com.game.business.banner;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.business.banner.mapper.BannerChartConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lw
 * @version 1.0
 * @since 2023-10-01
 */
@Service
public class BannerChartConfigServiceImpl implements BannerChartConfigService {

    @Resource
    private BannerChartConfigMapper bannerChartConfigMapper;

    @Override
    public List<BannerChartConfigOutDto> bannerChartConfigList() {
        return bannerChartConfigMapper.bannerChartConfigList();
    }
}
