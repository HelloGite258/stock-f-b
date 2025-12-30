package com.game.brazil.user.info;

import com.game.brazil.user.dto.*;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@Api(tags = "新用户功能")
@RequestMapping("/user")
public class UserInfoController {

    @Resource
    private UserLeverService playerLeverService;


    @PassToken
    @PostMapping("/login/login")
    @ApiOperation(value = "玩家登录", notes = "玩家登录")
    public ProResult<UserLoginOutDto> login(@Validated @RequestBody UserLoginDto dto) {
        return ProResult.success(playerLeverService.login(dto));
    }


    @PassToken
    @GetMapping("/login/loginByToken")
    @ApiOperation(value = "玩家登录-快捷登录", notes = "玩家登录-快捷登录")
    public ProResult<UserLoginOutDto> loginByToken(@RequestParam String token) {
        return ProResult.success(playerLeverService.loginByToken(token));
    }

    @PostMapping("/login/regis")
    @ApiOperation(value = "玩家注册", notes = "玩家注册")
    @PassToken
    public ProResult<UserLoginOutDto> regis(@Validated @RequestBody UserRegisDto dto) {
        return ProResult.success(playerLeverService.regis(dto));
    }

    @PostMapping("/login/setRegisIp/{code}")
    @ApiOperation(value = "设置初始进入网站的邀请码", notes = "设置初始进入网站的邀请码")
    @PassToken
    public ProResult<?> setRegisIp(@PathVariable String code, HttpServletRequest request) {
        playerLeverService.setRegisIp(code,request);
        return ProResult.success();
    }


    @PostMapping("/login/setRegisIpAgent/{code}")
    @ApiOperation(value = "设置初始进入网站的邀请码-代理", notes = "设置初始进入网站的邀请码-代理")
    @PassToken
    public ProResult<?> setRegisIpAgent(@PathVariable String code, HttpServletRequest request) {
        playerLeverService.setRegisIpAgentInviteCode(code,request);
        return ProResult.success();
    }


    @PostMapping("/login/setRegisIpWorker/{code}")
    @ApiOperation(value = "设置初始进入网站的邀请码-业务员", notes = "设置初始进入网站的邀请码-业务员")
    @PassToken
    public ProResult<?> setRegisIpWorker(@PathVariable String code, HttpServletRequest request) {
        playerLeverService.setRegisIpWorkerInviteCode(code,request);
        return ProResult.success();
    }

    @GetMapping("/gameUser")
    @ApiOperation(value = "玩家信息获取", notes = "玩家信息获取")
    public ProResult<UserInfo> getGameUser() {
        return ProResult.success(playerLeverService.getGameUser());
    }


    @PutMapping("/userPersonData/{type}")
    @ApiOperation(value = "修改登录支付密码", notes = "修改登录支付密码")
    public ProResult<?> getUserPersonData(@PathVariable Integer type, @RequestBody UserPersonPutInDto userPersonInDto) {
        playerLeverService.getUserPersonData(type, userPersonInDto);
        return ProResult.success();
    }

    @PostMapping("/userSet")
    @ApiOperation(value = "绑定支付密码", notes = "绑定支付密码")
    public ProResult<?> bindSecurityPwd(@Validated @RequestBody UserSecurityPwdInDto userSecurityPwdInDto) {
        playerLeverService.bindSecurityPwd(userSecurityPwdInDto);
        return ProResult.success();
    }

    @PostMapping("/takeCard")
    @ApiOperation(value = "添加银行卡", notes = "添加银行卡")
    public ProResult<?> postTakeCard(@Validated @RequestBody TakeCardAddInDto takeCardAddInDto) {
        playerLeverService.postTakeCard(takeCardAddInDto);
        return ProResult.success();
    }
    @PostMapping("/takeUsdtCard")
    @ApiOperation(value = "添加虚拟货币钱包", notes = "添加虚拟货币钱包")
    public ProResult<?> takeUsdtCard(@Validated @RequestBody TakeUsdtCardAddInDto dto) {
        playerLeverService.postTakeUsdtCard(dto);
        return ProResult.success();
    }
}
