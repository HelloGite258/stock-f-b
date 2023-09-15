package com.game.business.customer;

import com.game.business.game.dto.out.CustomerListOutDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface CustomerService {


    /**
     * 获取客服配置
     * @return
     */
    List<CustomerListOutDto> getCustomerServiceContactInformation(HttpServletRequest servletRequest);

}
