package com.game.business;

import com.game.business.player.PlayerServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("test")
public class TestController {

    @Resource
    PlayerServiceImpl playerService;

    @RequestMapping("sendCode")
    public void sendCode() {
       // playerService.sendCode("test", "15260950468", "test",5, "", "");
    }

}
