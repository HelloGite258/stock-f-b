package com.game.business.customer;

import com.game.business.customer.dto.out.CustomerListOutDto;

import java.util.List;
import java.util.Map;

public interface CustomerService {


    /**
     * 获取客服配置
     * @return
     */
    Map<String,List<CustomerListOutDto>> getCustomerServiceContactInformation(Long agentId);

}
