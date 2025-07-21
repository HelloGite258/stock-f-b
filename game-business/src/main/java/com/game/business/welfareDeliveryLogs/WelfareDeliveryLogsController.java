//package com.game.business.welfareDeliveryLogs;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
//import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiImplicitParam;
//import io.swagger.annotations.ApiImplicitParams;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//
//@RestController
//@RequestMapping("welfareReceive")
//@Api(tags = "活动奖励")
//public class WelfareDeliveryLogsController {
//
//    @Resource
//    WelfareDeliveryLogsService welfareDeliveryLogsService;
//
//    @PostMapping("getMyWelfareReceive")
//    @ApiOperation(value = "获取我的奖励列表", notes = "获取我的奖励列表")
//    @PassToken
//    public ProResult<IPage<WelfareDeliveryLogsOutDto>> getMyWelfareReceive(@RequestBody WelfareDeliveryLogsInDto welfareDeliveryLogsInDto) {
//        return ProResult.success(welfareDeliveryLogsService.getMyWelfareReceive(welfareDeliveryLogsInDto));
//    }
//
//    @GetMapping("clickWelfareReceive")
//    @ApiOperation(value = "领取我的奖励", notes = "领取我的奖励")
//    public ProResult<WelfareDeliveryLogsOutDto> clickWelfareReceive(Long id) {
//        return ProResult.success(welfareDeliveryLogsService.clickWelfareReceive(id));
//    }
//
//    @GetMapping("clickAllWelfareReceive")
//    @ApiOperation(value = "领取我指定类型底下的奖励", notes = "领取我指定类型底下的奖励")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "type", value = "活动类型 为空领取全部类型", dataType = "Integer"),
//    })
//    public ProResult<?> clickAllWelfareReceive(Integer type) {
//        welfareDeliveryLogsService.clickAllWelfareReceive(type);
//        return ProResult.success();
//    }
//
//}
