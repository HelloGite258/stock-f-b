package com.game.business.banner;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("banner")
@Api(tags = "首页轮播图")
public class BannerChartConfigController {

    @Resource
    BannerChartConfigService bannerChartConfigService;

    @PassToken
    @GetMapping("bannerList")
    @ApiOperation(value = "获取轮播图列表", notes = "获取轮播图列表")
    public ProResult<List<BannerChartConfigOutDto>> bannerChartConfigList(HttpServletRequest servletRequest){
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(bannerChartConfigService.bannerChartConfigList(agentInfo.getId()));
    }
}
