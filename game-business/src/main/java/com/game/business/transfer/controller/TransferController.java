/*
package com.game.business.transfer.controller;

import com.alibaba.fastjson.JSONObject;
import com.game.business.game.dto.GameCategoryOutDto;
import com.game.business.transfer.TransferService;
import com.game.business.transfer.dto.TransferInDto;
import com.game.common.annotation.token.PassToken;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

*/
/**
 * @author Yu
 * date 2023-10-27 17:37
 * Version 1.0
 * @ClassName TransferController
 * @Description TODO
 *//*

@RestController
@RequestMapping("transfer")
@Api(tags = "转账")
public class TransferController {

    @Resource
    private TransferService transferService;

    @ApiOperation(value = "获取指定游戏余额", notes = "获取指定游戏余额")
    @GetMapping("queryPlatBalance")
    public ProResult<BigDecimal> queryPlatBalance(@RequestParam String platType) {
        return ProResult.success(transferService.queryPlatBalance(platType));
    }

    @ApiOperation(value = "获取所有游戏余额", notes = "获取所有游戏余额")
    @GetMapping("queryAllBalance")
    public ProResult<List<JSONObject>> queryAllBalance() {
        return ProResult.success(transferService.queryAllBalance());
    }

    @ApiOperation(value = "转入余额到对应游戏平台", notes = "转入余额到对应游戏平台")
    @GetMapping("transferInToPlat")
    public ProResult<BigDecimal> transferInToPlat(@RequestBody @Validated TransferInDto dto) {
        return ProResult.success(transferService.transferInToPlat(dto));
    }

    @ApiOperation(value = "转出余额到对应游戏平台", notes = "转出余额到对应游戏平台")
    @GetMapping("transferOutToPlat")
    public ProResult<BigDecimal> transferOutToPlat(@RequestBody @Validated TransferInDto dto) {
        return ProResult.success(transferService.transferOutToPlat(dto));
    }

}
*/
