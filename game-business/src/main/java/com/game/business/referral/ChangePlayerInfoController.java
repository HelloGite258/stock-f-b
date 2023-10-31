package com.game.business.referral;

import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@Api(tags = "玩家邀请")
@RequestMapping("change")
public class ChangePlayerInfoController {

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @GetMapping("changePlayerInfoCount")
    @ApiOperation(value = "玩家邀请数据查询", notes = "玩家邀请数据查询")
    public ProResult<?> changePlayerInfoCount(){
        return ProResult.success(changePlayerInfoService.changePlayerInfoCount());
    }

    @GetMapping("effectiveBetting")
    @ApiOperation(value = "获取玩家有效投注和总返利", notes = "获取玩家有效投注和总返利")
    public ProResult<?> effectiveBetting(@RequestParam("searchDay") Long searchDay){
        return ProResult.success(changePlayerInfoService.effectiveBetting(searchDay));
    }
}
