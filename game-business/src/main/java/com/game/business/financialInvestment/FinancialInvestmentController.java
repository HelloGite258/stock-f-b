package com.game.business.financialInvestment;

import com.game.business.financialInvestment.dto.in.FinancialInvestmentInDto;
import com.game.business.financialInvestment.dto.out.FinancialInvestmentOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Annd
 */
@RestController
@RequestMapping("financialInvestment")
@Api(tags = "投资理财")
public class FinancialInvestmentController {
    @Resource
    private FinancialInvestmentService financialInvestmentService;

    @PassToken
    @GetMapping("financialInvestmentConfig")
    @ApiOperation(value = "投资理财配置信息", notes = "投资理财配置信息")
    public ProResult<List<FinancialInvestmentOutDto>> getFinancialInvestmentConfig() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(financialInvestmentService.getFinancialInvestmentConfig(agentInfo.getSiteId()));
    }

    @PostMapping("getFinancialInvestmentParticipate")
    @ApiOperation(value = "投资理财参与", notes = "投资理财参与")
    public ProResult<?> getFinancialInvestmentParticipate(@RequestBody @Validated FinancialInvestmentInDto financialInvestmentInDto) {
        return ProResult.success(financialInvestmentService.getFinancialInvestmentParticipate(financialInvestmentInDto.getActivityType(), financialInvestmentInDto.getPayType()));
    }

    @PostMapping("getFinancialInvestmentReceive")
    @ApiOperation(value = "投资理财领取", notes = "投资理财领取")
    public ProResult<?> getFinancialInvestmentReceive(@RequestBody @Validated FinancialInvestmentInDto financialInvestmentInDto) {
        financialInvestmentService.getFinancialInvestmentReceive(financialInvestmentInDto.getActivityType());
        return ProResult.success();
    }
}
