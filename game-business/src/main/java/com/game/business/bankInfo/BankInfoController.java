package com.game.business.bankInfo;

import com.game.business.bankInfo.dto.ChannelInfoOutDto;
import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.entity.brazil.BrazilPayChannelInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

//@RestController
//@RequestMapping("bankInfo")
//@Api(tags = "银行配置")
public class BankInfoController {

    @Resource
    private BankInfoService bankInfoService;

//    @GetMapping("getChannelType")
//    @ApiOperation(value = "获取可用渠道", notes = "获取可用渠道")
//    @PassToken
//    public ProResult<List<ChannelInfoOutDto>> getChannelType(Integer type) {
//        return ProResult.success(bankInfoService.getChannelType(type,ThreadLocalUserData.getAgent().getId()));
//    }

//    @GetMapping("bankActiveList")
//    @ApiOperation(value = "获取银行分类列表", notes = "获取银行分类列表")
//    @PassToken
//    public ProResult<List<QueryBankActiveOutDto>> bankActiveList(String channelType) {
//        return ProResult.success(bankInfoService.queryBankActiveList(ThreadLocalUserData.getAgent().getId(), channelType));
//    }

}
