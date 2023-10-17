package com.game.business.customer.mapper;

import com.game.business.customer.dto.out.CustomerListOutDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Mapper
public interface CustomerMapper {
    List<CustomerListOutDto> getCustomerServiceContactInformation(@Param("agentId") Long agentId);
}
