package com.game.business.controller;

import com.game.common.annotation.token.PassToken;
import com.game.business.dto.in.*;
import com.game.business.service.HashCommonService;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 22:43
 */
@Slf4j
@RestController
@Api(tags = "hash通用功能")
@RequestMapping("/hash")
public class HashCommonController {


    @Resource
    private HashCommonService hashCommonService;

    @PostMapping("/register")
    @PassToken
    public ProResult<?> register(@RequestBody @Validated CreatePlayerInDto dto) throws Exception {
        hashCommonService.createPlayer(dto);
        return ProResult.success();
    }

    @PostMapping("/login")
    @PassToken
    public ProResult<?> login(@RequestBody @Validated PlayerLoginInDto dto, HttpServletRequest request) {
        return ProResult.success(hashCommonService.playerLogin(dto, request));
    }

    @PostMapping("/modifyPassword")
    public ProResult<?> modifyPassword(@RequestBody @Validated ModifyPasswordInDto dto, HttpServletRequest request) {
        hashCommonService.modifyPassword(dto, request);
        return ProResult.success();
    }

    @GetMapping("/logout")
    public ProResult<?> logout(HttpServletRequest request) {
        hashCommonService.playerLoginOut(request);
        return ProResult.success();
    }

    @GetMapping("/baseInfo")
    public ProResult<?> baseInfo(HttpServletRequest request) {
        return ProResult.success(hashCommonService.queryPlayerBaseInfo(request));
    }

    @PostMapping("/bindWithdrawPassword")
    public ProResult<?> bindWithdrawPassword(@RequestBody @Validated BindWithdrawPasswordInDto dto, HttpServletRequest request) {
        hashCommonService.bindWithdrawPassword(dto, request);
        return ProResult.success();
    }

    @PostMapping("/bindAddress")
    public ProResult<?> bindAddress(@RequestBody @Validated String address,HttpServletRequest request){
        hashCommonService.bindAddress(address,request);
        return ProResult.success();
    }

    @PostMapping("/changeWithdrawPassword")
    public ProResult<?> changeWithdrawPassword(@RequestBody @Validated ChangeWithdrawPasswordInDto dto, HttpServletRequest request) {
        hashCommonService.changeWithdrawPassword(dto, request);
        return ProResult.success();
    }

    @GetMapping("/refreshDeposit")
    public ProResult<?> refreshDeposit(HttpServletRequest request) {
        return ProResult.success(hashCommonService.refreshDeposit(request));
    }

    @PostMapping("/withdraw")
    public ProResult<?> withdraw(@RequestBody @Validated PlayerWithdrawInDto dto, HttpServletRequest request) {
        hashCommonService.playerWithdraw(dto, request);
        return ProResult.success();
    }

    @PostMapping("/conversion")
    public ProResult<?> conversion(@RequestBody @Validated String num,HttpServletRequest request){
        hashCommonService.conversion(num,request);
        return ProResult.success();
    }

    @GetMapping("/queryLotteryGameDetail")
    @PassToken
    public ProResult<?> queryLotteryGameDetail(HttpServletRequest request) {
        return ProResult.success(hashCommonService.queryLotteryGameDetail());
    }

    @GetMapping("/queryLotteryConfig")
    @PassToken
    public ProResult<?> queryLotteryConfig(HttpServletRequest request) {
        return ProResult.success(hashCommonService.queryLotteryConfig());
    }

    @PostMapping("/bet")
    public ProResult<?> playerBet(@RequestBody @Validated PlayerBetInDto dto, HttpServletRequest request) {
        return ProResult.success(hashCommonService.playerBet(dto, request));
    }

    @GetMapping("/translations")
    public ProResult<?> queryPlayerTransactionRecords(PlayerTrscationRecordsInDto dto, HttpServletRequest request) {
        return ProResult.success(hashCommonService.queryPlayerTransactionRecords(dto, request));
    }

    @PassToken
    @GetMapping("/hashGameList")
    public ProResult<?> hashGameList() {
        return ProResult.success(hashCommonService.queryHashGameList("HASH"));
    }

    @GetMapping("/queryLotteryGameLog")
    public ProResult<?> queryLotteryGameLog(QueryLotterGameLogInDto inDto,HttpServletRequest servletRequest) {
        return ProResult.success(hashCommonService.queryLotteryGameLog(inDto,servletRequest));
    }

    @GetMapping("/queryHashGameLog")
    public ProResult<?> queryHashGameLog(QueryHashGameLogInDto inDto,HttpServletRequest servletRequest) {
        return ProResult.success(hashCommonService.queryHashGameLog(inDto,servletRequest));
    }

    @GetMapping("/queryLotteryHistory")
    @PassToken
    public ProResult<?> queryLotteryHistory(BasePageInDto inDto) {
        return ProResult.success(hashCommonService.queryLotteryHistory(inDto));
    }

    @GetMapping("/queryReferralConfig")
    @PassToken
    public ProResult<?> queryReferralConfig() {
        return ProResult.success(hashCommonService.queryReferralConfigs());
    }

    @GetMapping("/receiveReferralAmount")
    public ProResult<?> receiveReferralAmount(HttpServletRequest servletRequest) {
        hashCommonService.receiveReferralAmount(servletRequest);
        return ProResult.success();
    }

    @GetMapping("/queryReferralAmountDetail")
    public ProResult<?> queryReferralAmountDetail(HttpServletRequest servletRequest) {
        return ProResult.success(hashCommonService.queryReferralAmountDetail(servletRequest));
    }

    @GetMapping("/queryReferralDetail")
    public ProResult<?> queryReferralDetail(QueryReferralDetailInDto inDto,HttpServletRequest servletRequest) {
        return ProResult.success(hashCommonService.queryReferralDetail(inDto,servletRequest));
    }

    @GetMapping("/getCustomerServiceContactInformation")
    @PassToken
    public ProResult<?> getCustomerServiceContactInformation() {
        return ProResult.success(hashCommonService.getCustomerServiceContactInformation());
    }


}
