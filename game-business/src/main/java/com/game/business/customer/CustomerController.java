package com.game.business.customer;

import com.game.business.banner.dto.out.BannerChartConfigOutDto;
import com.game.business.customer.dto.out.CustomerListOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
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
import java.util.Map;

/**
 * @author Yu
 * date 2023-10-17 16:29
 * Version 1.0
 * @ClassName CustomerController
 * @Description TODO
 */
@RestController
@RequestMapping("/customer")
@Api(tags = "客服配置")
public class CustomerController {

    @Resource
    CustomerService customerService;

    @PassToken
    @GetMapping("/list")
    @ApiOperation(value = "获取客服列表", notes = "获取客服列表")
    public ProResult<Map<Integer,List<CustomerListOutDto>>> bannerChartConfigList(HttpServletRequest servletRequest){
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(customerService.getCustomerServiceContactInformation(agentInfo.getId()));
    }

}
