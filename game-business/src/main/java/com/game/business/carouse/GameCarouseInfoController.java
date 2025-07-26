//package com.game.business.carouse;
//
//import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.enums.ServiceErrorCode;
//import com.game.err.ServiceBaseException;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import javax.annotation.Resource;
//import java.util.List;
//
//@RestController
//@RequestMapping("carouse")
//@Api(tags = "活动列表")
//public class GameCarouseInfoController {
//
//    @Resource
//    private GameCarouseInfoService gameCarouseInfoService;
//
//    @PassToken
//    @GetMapping("gameCarouseInfoList")
//    @ApiOperation(value = "获取活动列表", notes = "获取活动列表")
//    public ProResult<List<GameCarouseInfoOutDto>> gameCarouseInfoList() {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        return ProResult.success(gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId()));
//    }
//
//    @PassToken
//    @GetMapping("gameCarouseInfoByType")
//    @ApiOperation(value = "根据类型获取活动", notes = "根据类型获取活动")
//    public ProResult<GameCarouseInfoOutDto> gameCarouseInfoByType(Integer type) {
//        if (type==null){
//            return ProResult.success(new GameCarouseInfoOutDto());
//        }
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        if (agentInfo == null) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
//        }
//        List<GameCarouseInfoOutDto> list=gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId());
//        for (GameCarouseInfoOutDto gameCarouseInfoOutDto : list) {
//            if(gameCarouseInfoOutDto.getActivityType().equals(type)){
//                return ProResult.success(gameCarouseInfoOutDto);
//            }
//        }
//        return ProResult.success(new GameCarouseInfoOutDto());
//    }
//
//}
