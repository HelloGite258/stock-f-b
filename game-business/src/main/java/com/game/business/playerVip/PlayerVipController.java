//package com.game.business.playerVip;
//
//import com.game.common.annotation.token.PassToken;
//import com.game.utils.login.dto.PlayerRedisEntity;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.dto.BrazilPlayerVipInfoDto;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import javax.annotation.Resource;
//import java.util.List;
//
//
//@RestController
//@RequestMapping("playerVip")
//@Api(tags = "玩家VIP")
//public class PlayerVipController {
//
//    @Resource
//    private PlayerVipService playerVipService;
//
//    @PassToken
//    @GetMapping("playerVipConfig")
//    @ApiOperation(value = "玩家VIP列表", notes = "玩家VIP列表")
//    public ProResult<List<BrazilPlayerVipInfoDto>> playerVipLevel(){
//        AgentInfo agentInfo=ThreadLocalUserData.getAgent();
//        if(agentInfo==null){
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(playerVipService.queryVipList(agentInfo.getId()));
//    }
//
//    @GetMapping("getPlayerVipUpgrade")
//    @ApiOperation(value = "玩家VIP升级", notes = "玩家VIP升级")
//    public ProResult<?> getPlayerVipUpgrade(){
//        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
//        playerVipService.getPlayerVipUpgrade(playerRedisEntity.getPlayerInfo());
//        return ProResult.success();
//    }
//
//}
