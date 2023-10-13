package com.game.business.message;

import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("message")
public class MessageController {

    @Resource
    private MessageService messageService;

    @GetMapping("currentUserMessage")
    public ProResult<?> currentUserMessage(HttpServletRequest request){
        return ProResult.success(messageService.currentUserMessage(request));
    }
}
