package com.game.business.message;

import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("message")
@Api(tags = "玩家消息相关")
public class MessageController {

    @Resource
    private MessageService messageService;

    @GetMapping("currentUserMessage")
    @ApiOperation(value = "获取消息列表", notes = "获取消息列表")
    public ProResult<List<SysMessage>> currentUserMessage(HttpServletRequest request){
        return ProResult.success(messageService.currentUserMessage(request));
    }
}
