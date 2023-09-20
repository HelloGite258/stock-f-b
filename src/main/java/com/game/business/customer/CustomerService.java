package com.game.business.customer;

import com.game.business.customer.dto.out.CustomerListOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface CustomerService {


    /**
     * 获取客服配置
     * @return
     */
    List<CustomerListOutDto> getCustomerServiceContactInformation(HttpServletRequest servletRequest);

}
