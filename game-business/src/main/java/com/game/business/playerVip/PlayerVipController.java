package com.game.business.playerVip;

import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("playerVip")
public class PlayerVipController {

    @Resource
    private PlayerVipService playerVipService;

/*    @GetMapping("playerVipLevel")
    public ProResult<?> playerVipLevel(HttpServletRequest request){
        return ProResult.success(playerVipService.playerVipLevel(request));
    }*/

}
