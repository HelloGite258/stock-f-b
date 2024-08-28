package com.game.business.carouse.inviteDeposit;

import com.game.business.carouse.dto.out.InviteDepositOutDto;
import com.game.business.carouse.redMoney.RedMoneyService;
import com.game.business.carouse.redMoney.dto.ReqMoneyQueryOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;

@RestController
@RequestMapping("inviteDeposit")
@Api(tags = "邀请充值返利")
public class InviteDepositController {

    @Resource
    private InviteDepositService inviteDepositService;

    @GetMapping("queryInviteDepositDetail")
    @ApiOperation(value = "邀请充值返利 活动查询", notes = "邀请充值返利 活动查询")
    @PassToken
    public ProResult<InviteDepositOutDto> queryInviteDepositDetail(HttpServletRequest httpServletRequest) throws ParseException {
        return ProResult.success(inviteDepositService.queryInviteDepositDetail(httpServletRequest));
    }

    @PostMapping("getReward")
    @ApiOperation(value = "领取奖励", notes = "领取奖励")
    public ProResult<BigDecimal> getReward(HttpServletRequest request) throws ParseException {
        return ProResult.success(inviteDepositService.getReward(request));
    }

}
