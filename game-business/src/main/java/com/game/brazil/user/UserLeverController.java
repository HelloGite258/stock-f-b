package com.game.brazil.user;

import com.game.brazil.user.dto.*;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/5
 */
@RestController
@RequestMapping("/user")
public class UserLeverController {

    @Resource
    private UserLeverService playerLeverService;

    @GetMapping("/gameUser")
    @ApiOperation(value = "玩家信息获取", notes = "玩家信息获取")
    public ProResult<UserInfo> getGameUser() {
        return ProResult.success(playerLeverService.getGameUser());
    }

    @PassToken
    @PostMapping("/login/login")
    @ApiOperation(value = "玩家登录", notes = "玩家登录")
    public ProResult<UserLoginOutDto> login(@Validated @RequestBody UserLoginDto dto) {
        return ProResult.success(playerLeverService.login(dto));
    }


    @GetMapping("/vipLever/{userId}")
    @ApiOperation(value = "玩家奖励记录", notes = "玩家奖励记录")
    public ProResult<Object> getLever(@PathVariable("userId") Long userId) {
        return ProResult.success(playerLeverService.getLever(userId));
    }


    @PostMapping("/pointsLuck")
    @ApiOperation(value = "玩家可领取奖励", notes = "玩家可领取奖励")
    public ProResult<?> pointsLuck() {
        return ProResult.success(playerLeverService.pointsLuck());
    }


    @PostMapping("/userSet")
    @ApiOperation(value = "绑定支付密码", notes = "绑定支付密码")
    public ProResult<?> bindSecurityPwd(@Validated @RequestBody UserSecurityPwdInDto userSecurityPwdInDto) {
        playerLeverService.bindSecurityPwd(userSecurityPwdInDto);
        return ProResult.success();
    }


    @GetMapping("/takeCard/{type}")
    @ApiOperation(value = "获取银行卡列表", notes = "获取银行卡列表")
    public ProResult<Object> getTakeCard(@PathVariable("type") Integer type) {
        return ProResult.success(playerLeverService.getTakeCard(type));
    }


    @PutMapping("/takeCard/{type}")
    @ApiOperation(value = "验证支付密码", notes = "验证支付密码")
    public ProResult<Object> putTakeCard(@PathVariable("type") Integer type, @Validated @RequestBody TakeCardInDto takeCardInDto) {
        return ProResult.success(playerLeverService.putTakeCard(type, takeCardInDto.getTake_password()));
    }

    @PostMapping("/takeCard")
    @ApiOperation(value = "添加银行卡", notes = "添加银行卡")
    public ProResult<?> postTakeCard(@Validated @RequestBody TakeCardAddInDto takeCardAddInDto) {
        playerLeverService.postTakeCard(takeCardAddInDto);
        return ProResult.success();
    }

    @DeleteMapping("/takeCard/{id}")
    @ApiOperation(value = "默认取款银行卡", notes = "默认取款银行卡")
    public ProResult<List<TakeCardDto>> deleteTakeCard(@PathVariable("id") Long id) {
        return ProResult.success(playerLeverService.deleteTakeCard(id));
    }

    @GetMapping("/userPersonData")
    @ApiOperation(value = "绑定信息", notes = "绑定信息")
    public ProResult<UserPersonOutDto> getUserPersonData() {
        return ProResult.success(playerLeverService.getUserPersonData());
    }


    @PostMapping("/userPersonData")
    @ApiOperation(value = "绑定邮箱", notes = "绑定邮箱")
    public ProResult<?> getUserPersonData(@Validated @RequestBody UserPersonInDto userPersonInDto) {
        playerLeverService.getUserPersonData(userPersonInDto);
        return ProResult.success();
    }

    @PutMapping("/userPersonData/{type}")
    @ApiOperation(value = "修改登录支付密码", notes = "修改登录支付密码")
    public ProResult<?> getUserPersonData(@PathVariable Integer type, @RequestBody UserPersonPutInDto userPersonInDto) {
        playerLeverService.getUserPersonData(type, userPersonInDto);
        return ProResult.success();
    }

}
