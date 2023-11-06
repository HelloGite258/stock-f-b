package com.game.business.carouse.dailyCheckIn;

import com.YLZ.game.constants.BaseConstants;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.welfareDeliveryLogs.WelfareDeliveryLogsService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("dailyCheckIn")
public class DailyCheckInController {

    @Resource
    private GameCarouseInfoService gameCarouseInfoService;
    @Resource
    private WelfareDeliveryLogsService welfareDeliveryLogsService;

    @RequestMapping("getMyCheckInHistory")
    public ProResult<?> getMyCheckInHistory() {
        return ProResult.success();
    }

    @GetMapping("getCheckInCarouseInfo")
    @ApiOperation(value = "获取签到活动列表", notes = "获取签到活动列表")
    public ProResult<GameCarouseInfoOutDto> getCheckInReward() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        GameCarouseInfoOutDto gameCarouseInfoOutDto = new GameCarouseInfoOutDto();
        for (GameCarouseInfoOutDto carouseInfoOutDto : gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId())) {
            if (carouseInfoOutDto.getActivityType().equals(BaseConstants.CAROUSE_TYPE_SIGN)) {
                gameCarouseInfoOutDto = carouseInfoOutDto;
                break;
            }
        }
        return ProResult.success(gameCarouseInfoOutDto);
    }

    @RequestMapping("getMyCheckInReward")
    public ProResult<?> getMyCheckInReward() {
        return ProResult.success();
    }

}
