package com.game.business.player;

import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.business.player.dto.in.RegisterPlayerInDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachVirtualInfo;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
@RequestMapping("player")
public class PlayerController {
    @Resource
    PlayerService playerService;

    @PassToken
    @RequestMapping("sendCode")
    public ProResult<?> sendCode(String phone) {
        return ProResult.success(playerService.sendCode(phone));
    }

    @PassToken
    @RequestMapping("getLoginVerificationCode/{id}")
    public ProResult<?> getLoginVerificationCode(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        playerService.getLoginVerificationCode(id, response);
        return ProResult.success();
    }

    @PassToken
    @RequestMapping("register")
    public ProResult<?> register(@RequestBody RegisterPlayerInDto dto) {
        playerService.registerPlayer(dto);
        return ProResult.success();
    }

    @PassToken
    @RequestMapping("login")
    public ProResult<?> login(@RequestBody PlayerLoginInDto dto) {
        return ProResult.success(playerService.playerLogin(dto));
    }

    @PassToken
    @RequestMapping("loginOut")
    public ProResult<?> loginOut() {
        playerService.playerLoginOut();
        return ProResult.success();
    }

    @RequestMapping("getPlayerInfo")
    public ProResult<?> getPlayerInfo() {
        return ProResult.success(playerService.queryPlayerBaseInfo());
    }


    @RequestMapping("getPlayerBankInfoList")
    public ProResult<?> getPlayerBankInfoList() {
        return ProResult.success(playerService.getPlayerBankInfoList());
    }


    @RequestMapping("addPlayerBankInfo")
    public ProResult<?> addPlayerBankInfo(@RequestBody BrazilPlayerAttachBankInfo bankInfo) {
        playerService.addPlayerBankInfo(bankInfo);
        return ProResult.success();
    }
    @RequestMapping("addPlayerVirtualInfo")
    public ProResult<?> addPlayerVirtualInfo(@RequestBody BrazilPlayerAttachVirtualInfo virtualInfo) {
        playerService.addPlayerVirtualInfo(virtualInfo);
        return ProResult.success();
    }


}
