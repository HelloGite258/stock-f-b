package com.game.business.bankInfo;

import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("bankInfo")
@Api(tags = "银行配置")
public class BankInfoController {

    @Resource
    private BankInfoService bankInfoService;

    @GetMapping("bankActiveList")
    @ApiOperation(value = "获取银行分类列表", notes = "获取银行分类列表")
    public ProResult<List<QueryBankActiveOutDto>> bannerChartConfigList() {
        return ProResult.success(bankInfoService.queryBankActiveList(ThreadLocalUserData.getAgent().getId()));
    }

    @GetMapping("queryBankLimit")
    @ApiOperation(value = "获取银行充值提限制", notes = "获取银行充值提限制")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "limitType", value = "限制类型：1 银行卡 2 USDT", required = true, dataType = "Integer"),
    })
    public ProResult<BrazilPayBankLimitInfo> queryBankLimit(Integer limitType) {
        return ProResult.success(bankInfoService.queryBankLimit(ThreadLocalUserData.getAgent().getId(), limitType));
    }

}
