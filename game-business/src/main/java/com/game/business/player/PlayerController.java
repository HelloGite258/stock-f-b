package com.game.business.player;

import com.game.business.player.dto.in.ForgetPasswordInDto;
import com.game.business.player.dto.in.ForgetPasswordSendVerifyCodeInDto;
import com.game.business.player.dto.in.PlayerLoginInDto;
import com.game.business.player.dto.in.RegisterPlayerInDto;
import com.game.business.registration.RegistrationConfigurationService;
import com.game.business.registration.dto.out.RegistrationConfigurationOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachVirtualInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("player")
@Api(tags="玩家相关功能")
public class PlayerController {
    @Resource
    PlayerService playerService;

    @PassToken
    @GetMapping("validAccount")
    @ApiOperation(value = "注册时校验玩家账号是否重复", notes = "注册时校验玩家账号是否重复")
    public ProResult<?> playerAccountVaild(String playerAccount, HttpServletRequest request) {
        return ProResult.success(playerService.playerAccountVaild(playerAccount,request));
    }

    @PassToken
    @GetMapping("sendSmsCode")
    @ApiOperation(value = "发送手机短信验证码", notes = "发送手机短信验证码")
    public ProResult<?> sendCode(@ApiParam("发送类型")Integer type,
                                 @ApiParam("手机号码") String phone) {
        return ProResult.success(playerService.sendCode(type,phone));
    }


    @PassToken
    @GetMapping("getLoginVerificationCode/{id}")
    @ApiOperation(value = "获取登录验证码", notes = "获取登录验证码")
    public ProResult<?> getLoginVerificationCode(@PathVariable("id") String id, HttpServletResponse response) throws IOException {
        playerService.getLoginVerificationCode(id, response);
        return ProResult.success();
    }


    @PassToken
    @PostMapping("register")
    @ApiOperation(value = "玩家注册", notes = "玩家注册")
    public ProResult<?> register(@RequestBody @Validated RegisterPlayerInDto dto,HttpServletRequest request) {
        playerService.registerPlayer(dto,request);
        return ProResult.success();
    }

    @PassToken
    @PostMapping("login")
    @ApiOperation(value = "玩家登录", notes = "玩家登录")
    public ProResult<?> login(@RequestBody PlayerLoginInDto dto) {
        return ProResult.success(playerService.playerLogin(dto));
    }

    @PassToken
    @GetMapping("loginOut")
    @ApiOperation(value = "退出登录", notes = "退出登录")
    public ProResult<?> loginOut() {
        playerService.playerLoginOut();
        return ProResult.success();
    }

    @GetMapping("getPlayerInfo")
    @ApiOperation(value = "获取玩家信息", notes = "获取玩家信息")
    public ProResult<?> getPlayerInfo() {
        return ProResult.success(playerService.queryPlayerBaseInfo());
    }


    @GetMapping("getPlayerBankInfoList")
    @ApiOperation(value = "获取玩家账户信息", notes = "获取玩家账户信息")
    public ProResult<?> getPlayerBankInfoList() {
        return ProResult.success(playerService.getPlayerBankInfoList());
    }


    @PostMapping("addPlayerBankInfo")
    @ApiOperation(value = "添加银行卡", notes = "添加银行卡")
    public ProResult<?> addPlayerBankInfo(@RequestBody BrazilPlayerAttachBankInfo bankInfo) {
        playerService.addPlayerBankInfo(bankInfo);
        return ProResult.success();
    }
    @PostMapping("addPlayerVirtualInfo")
    @ApiOperation(value = "添加虚拟钱包地址", notes = "添加虚拟钱包地址")
    public ProResult<?> addPlayerVirtualInfo(@RequestBody BrazilPlayerAttachVirtualInfo virtualInfo) {
        playerService.addPlayerVirtualInfo(virtualInfo);
        return ProResult.success();
    }
    @PostMapping("forgetPwdSendVerifyCode")
    @ApiOperation(value = "忘记密码-发送验证码", notes = "忘记密码-发送验证码")
    public ProResult<?> forgetPwdSendVerifyCode(@RequestBody @Validated ForgetPasswordSendVerifyCodeInDto data,HttpServletRequest request) {
        playerService.forgetPwdSendVerifyCode(data,request);
        return ProResult.success();
    }
    @PostMapping("forgetPwdChangePwd")
    @ApiOperation(value = "忘记密码-修改密码", notes = "忘记密码-修改密码")
    public ProResult<?> forgetPwdChangePwd(@RequestBody @Validated ForgetPasswordInDto data, HttpServletRequest request) {
        playerService.forgetPwdChangePwd(data,request);
        return ProResult.success();
    }

}
