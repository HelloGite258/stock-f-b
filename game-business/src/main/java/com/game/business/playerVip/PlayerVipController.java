package com.game.business.playerVip;

import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("playerVip")
@Api(tags = "玩家VIP")
public class PlayerVipController {

    @Resource
    private PlayerVipService playerVipService;

    @GetMapping("playerVipConfig")
    @ApiOperation(value = "玩家VIP列表", notes = "玩家VIP列表")
    public ProResult<List<BrazilPlayerVipInfo>> playerVipLevel(HttpServletRequest request){
        AgentInfo agentInfo=ThreadLocalUserData.getAgent();
        if(agentInfo==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
        return ProResult.success(playerVipService.queryVipList(agentInfo.getId()));
    }

}
