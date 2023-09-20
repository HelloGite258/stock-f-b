package com.game.business.customer;

import com.game.business.customer.dto.out.CustomerListOutDto;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.brazil.agentDomainName.mapper.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.brazil.area.service.BrazilAgentGameDomainService;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author Yu
 * date 2023-09-13 18:31
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Override
    public List<CustomerListOutDto> getCustomerServiceContactInformation(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return null;
    }


}
