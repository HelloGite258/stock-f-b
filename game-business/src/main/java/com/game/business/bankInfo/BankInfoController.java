package com.game.business.bankInfo;

import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.err.ServiceException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("bankInfo")
@Api(tags = "银行配置")
public class BankInfoController {

    @Resource
    private BankInfoService bankInfoService;

    @GetMapping("bankActiveList")
    @ApiOperation(value = "获取银行分类列表", notes = "获取银行分类列表")
    public ProResult<List<QueryBankActiveOutDto>> bannerChartConfigList(HttpServletRequest servletRequest){
        AgentInfo agentInfo= ThreadLocalUserData.getAgent();
        if(agentInfo==null){
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(bankInfoService.queryBankActiveList(agentInfo.getId()));
    }

}
