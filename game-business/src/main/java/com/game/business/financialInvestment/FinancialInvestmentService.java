package com.game.business.financialInvestment;

import com.game.business.financialInvestment.dto.out.FinancialInvestmentOutDto;

import java.util.List;

public interface FinancialInvestmentService {
    List<FinancialInvestmentOutDto> getFinancialInvestmentConfig(Long agentId);

    void getFinancialInvestmentReceive(Integer activityType);

    String getFinancialInvestmentParticipate(Integer activityType, Long payType);
}
