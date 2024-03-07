package com.game.business.carouse.redMoney;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.carouse.redMoney.dto.ReqMoneyQueryOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping("redMoney")
@Api(tags = "红包雨活动")
public class RedMoneyController {

    @Resource
    private RedMoneyService redMoneyService;

    @GetMapping("queryRedMoney")
    @ApiOperation(value = "获取红包雨活动基本信息", notes = "获取红包雨活动基本信息")
    public ProResult<ReqMoneyQueryOutDto> queryRedMoney() throws ParseException {
        return ProResult.success(redMoneyService.queryRedMoney());
    }

    @PostMapping("getRedMoneyReward")
    @ApiOperation(value = "领取红包雨奖励", notes = "领取红包雨奖励")
    public ProResult<BigDecimal> getRedMoneyReward(HttpServletRequest request) throws ParseException {
        return ProResult.success(redMoneyService.getRedMoneyReward(request));
    }

}
