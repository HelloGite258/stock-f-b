package com.game.business.welfareDeliveryLogs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("welfareReceive")
public class WelfareDeliveryLogsController {

    @Resource
    WelfareDeliveryLogsService welfareDeliveryLogsService;

    @PostMapping("getMyWelfareReceive")
    @ApiOperation(value = "获取我的奖励列表", notes = "获取我的奖励列表")
    public ProResult<IPage<WelfareDeliveryLogsOutDto>> getMyWelfareReceive(@RequestBody WelfareDeliveryLogsInDto welfareDeliveryLogsInDto) {
        return ProResult.success(welfareDeliveryLogsService.getMyWelfareReceive(welfareDeliveryLogsInDto));
    }

    @GetMapping("clickWelfareReceive")
    @ApiOperation(value = "领取我的奖励", notes = "领取我的奖励")
    public ProResult<WelfareDeliveryLogsOutDto> clickWelfareReceive(Long id) {
        return ProResult.success(welfareDeliveryLogsService.clickWelfareReceive(id));
    }

}
