package com.game.business.banner;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("banner")
public class BannerChartConfigController {

    @Resource
    BannerChartConfigService bannerChartConfigService;

    @PassToken
    @RequestMapping("bannerList")
    public ProResult<List<BannerChartConfigOutDto>> bannerChartConfigList(){
        return ProResult.success(bannerChartConfigService.bannerChartConfigList());
    }
}
