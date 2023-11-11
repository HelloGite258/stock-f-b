package com.game.business.referral;

import com.game.business.referral.dto.ChangePlayerOutDto;
import com.game.business.referral.dto.InviteConfigDto;
import com.game.business.referral.dto.InviteParamConfigDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Api(tags = "玩家邀请")
@RequestMapping("change")
public class ChangePlayerInfoController {

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @PassToken
    @GetMapping("changePlayerInfoCount")
    @ApiOperation(value = "玩家邀请数据查询", notes = "玩家邀请数据查询")
    public ProResult<ChangePlayerOutDto> changePlayerInfoCount(){
        return ProResult.success(changePlayerInfoService.changePlayerInfoCount());
    }

    @GetMapping("effectiveBetting")
    @ApiOperation(value = "获取玩家有效投注和总返利", notes = "获取玩家有效投注和总返利")
    public ProResult<?> effectiveBetting(){
        return ProResult.success(changePlayerInfoService.effectiveBetting());
    }

    @PassToken
    @GetMapping("queryInviteCarouseConfigList")
    @ApiOperation(value = "获取邀请活动配置以及是否可领取对应奖励", notes = "获取邀请活动配置以及是否可领取对应奖励")
    public ProResult<InviteConfigDto> queryInviteCarouseConfigList(){
        return ProResult.success(changePlayerInfoService.queryInviteCarouseConfigList());
    }

    @GetMapping("getInviteCarouseReward")
    @ApiOperation(value = "领取对应邀请宝箱奖励", notes = "领取对应邀请宝箱奖励")
    public ProResult<?> getInviteCarouseReward(@RequestParam Integer inviteNum, HttpServletRequest request){
        changePlayerInfoService.getInviteCarouseReward(inviteNum,request);
        return ProResult.success();
    }

}
