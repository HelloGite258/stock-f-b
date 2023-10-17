package com.game.business.customer;

import com.game.business.customer.dto.out.CustomerListOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface CustomerService {


    /**
     * 获取客服配置
     * @return
     */
    Map<Integer,List<CustomerListOutDto>> getCustomerServiceContactInformation(HttpServletRequest servletRequest);

}
