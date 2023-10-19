package com.game.business.carouse;

import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("carouse")
@Api(tags = "活动列表")
public class GameCarouseInfoController {

    @Resource
    private GameCarouseInfoService gameCarouseInfoService;

    @PassToken
    @GetMapping("gameCarouseInfoList")
    @ApiOperation(value = "获取活动列表", notes = "获取活动列表")
    public ProResult<List<GameCarouseInfoOutDto>> gameCarouseInfoList(HttpServletRequest servletRequest) {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        return ProResult.success(gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId()));
    }

}
