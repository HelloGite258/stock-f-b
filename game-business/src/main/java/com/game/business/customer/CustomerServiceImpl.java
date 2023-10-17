package com.game.business.customer;

import com.game.business.customer.dto.out.CustomerListOutDto;
import com.game.business.customer.mapper.CustomerMapper;
import com.game.err.NoAgentInfoException;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Yu
 * date 2023-09-13 18:31
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;
    @Resource
    private CustomerMapper customerMapper;

    @Override
    public Map<Integer,List<CustomerListOutDto>> getCustomerServiceContactInformation(HttpServletRequest servletRequest) {
        String domain = servletRequest.getHeader("Origin");
        AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(domain);
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        List<CustomerListOutDto> customerList=customerMapper.getCustomerServiceContactInformation(agentInfo.getId());
        Map<Integer,List<CustomerListOutDto>> list=new HashMap<>();
        for (CustomerListOutDto customerListOutDto : customerList) {
            List<CustomerListOutDto> outDtos=list.get(customerListOutDto.getCustomerType());
            if(outDtos==null){
                outDtos=new ArrayList<>();
            }
            outDtos.add(customerListOutDto);
            list.put(customerListOutDto.getCustomerType(),outDtos);
        }
        return list;
    }


}
