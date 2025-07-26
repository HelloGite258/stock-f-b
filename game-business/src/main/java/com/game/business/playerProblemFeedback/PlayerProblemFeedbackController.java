//package com.game.business.playerProblemFeedback;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.playerProblemFeedback.dto.in.PlayerProblemFeedbackInOut;
//import com.game.business.playerProblemFeedback.dto.out.PlayerProblemFeedbackDtoOut;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//
///**
// * @author 13676
// * @date 2023/12/21
// */
//@RestController
//@RequestMapping("playerProblem")
//@Api(tags = "玩家问题反馈")
//public class PlayerProblemFeedbackController {
//    @Resource
//    private PlayerProblemFeedbackService playerProblemFeedbackService;
//
//    @PostMapping("playerProblemSubmit")
//    @ApiOperation(value = "玩家问题反馈-提交", notes = "玩家问题反馈-提交")
//    public ProResult<?> playerProblemSubmit(@RequestBody @Validated PlayerProblemFeedbackInOut playerProblemFeedbackInOut) {
//        playerProblemFeedbackService.playerProblemSubmit(playerProblemFeedbackInOut);
//        return ProResult.success();
//    }
//
//    @GetMapping("playerProblemTabulation")
//    @ApiOperation(value = "玩家问题反馈-提交列表", notes = "玩家问题反馈-提交列表")
//    public ProResult<IPage<PlayerProblemFeedbackDtoOut>> playerProblemTabulation(@ApiParam("页标") Integer pageNo,
//                                                                                 @ApiParam("页码") Integer pageSize,
//                                                                                 @ApiParam("查询类型 1.当天 2.昨天 3.近7天 4.近30天 不传默认当天") Integer searchDay) {
//        return ProResult.success(playerProblemFeedbackService.playerProblemTabulation(pageNo, pageSize, searchDay));
//    }
//}
