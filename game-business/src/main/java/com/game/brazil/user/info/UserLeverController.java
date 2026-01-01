package com.game.brazil.user.info;

import com.game.brazil.user.dto.*;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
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


    @GetMapping("/takeCard/{type}")
    @ApiOperation(value = "获取银行卡列表", notes = "获取银行卡列表")
    public ProResult<Object> getTakeCard(@PathVariable("type") Integer type) {
        return ProResult.success(playerLeverService.getTakeCard(type));
    }

    @GetMapping("/takeUsdtCard/{type}")
    @ApiOperation(value = "获取虚拟钱包列表", notes = "获取虚拟钱包列表")
    public ProResult<Object> takeUsdtCard(@PathVariable("type") Integer type) {
        return ProResult.success(playerLeverService.getTakeUsdtCard(type));
    }

    @GetMapping("/gameUser")
    @ApiOperation(value = "玩家信息获取", notes = "玩家信息获取")
    public ProResult<UserInfo> getGameUser() {
        return ProResult.success(playerLeverService.getGameUser());
    }


    @GetMapping("/lockWithdrawAmount")
    @ApiOperation(value = "玩家冻结中余额", notes = "玩家冻结中余额")
    public ProResult<BigDecimal> lockWithdrawAmount() {
        return ProResult.success(playerLeverService.lockWithdrawAmount());
    }

    @PutMapping("/takeCard/{type}")
    @ApiOperation(value = "验证支付密码", notes = "验证支付密码")
    public ProResult<Object> putTakeCard(@Validated @RequestBody TakeCardInDto takeCardInDto) {
        return ProResult.success(playerLeverService.putTakeCard(takeCardInDto.getTake_password()));
    }

    @DeleteMapping("/takeCard/{id}")
    @ApiOperation(value = "默认取款银行卡", notes = "默认取款银行卡")
    public ProResult<List<TakeCardDto>> deleteTakeCard(@PathVariable("id") Long id) {
        return ProResult.success(playerLeverService.deleteTakeCard(id));
    }

    @GetMapping("/updateUsdtCard/{id}")
    @ApiOperation(value = "默认取款虚拟账户", notes = "默认取款虚拟账户")
    public ProResult<List<TakeUsdtCardDto>> updateUsdtCard(@PathVariable("id") Long id) {
        return ProResult.success(playerLeverService.updateTakeUsdtCard(id));
    }

}
