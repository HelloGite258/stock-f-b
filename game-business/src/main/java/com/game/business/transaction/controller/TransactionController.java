//package com.game.business.transaction.controller;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.game.business.transaction.dto.*;
//import com.game.business.transaction.service.DepositService;
//import com.game.business.transaction.service.TranscationService;
//import com.game.business.transaction.service.WithdrawalService;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.*;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import javax.servlet.http.HttpServletRequest;
//import java.util.Map;
//
///**
// * @author Yu
// * @version 1.0
// * @since 2023-10-16 11:08
// */
//@RestController
//@RequestMapping("/transaction")
//@Api(tags = "玩家交易相关")
//public class TransactionController {
//
//    @Resource
//    private TranscationService transcationService;
//
//    @Resource
//    private WithdrawalService withdrawalService;
//
//    @Resource
//    private DepositService depositService;
//
//    /**
//     * 玩家充值
//     *
//     * @param deposit 充值参数
//     * @return 生成的订单
//     */
//    @ApiOperation(value = "玩家充值", notes = "玩家充值")
//    @PostMapping("submitDeposit")
//    public ProResult<QueryDwDetailInfoOutDto> submitDeposit(@RequestBody @Validated DepositInDto deposit) {
//        return ProResult.success(depositService.submitDeposit(deposit));
//    }
//
//    /**
//     * 玩家提现
//     *
//     * @param withdrawal 提现数据
//     * @return 提现订单
//     */
//    @PostMapping("subWithdrawal")
//    @ApiOperation(value = "玩家提现", notes = "玩家提现")
//    public ProResult<QueryDwDetailInfoOutDto> subWithdrawal(@RequestBody WithdrawalInDto withdrawal) {
//        return ProResult.success(withdrawalService.subWithdrawal(withdrawal));
//    }
//
//    @GetMapping("queryProcessingOrder")
//    @ApiOperation(value = "玩家处理中的提现订单", notes = "玩家处理中的提现订单")
//    public ProResult<QueryDwDetailInfoOutDto> queryProcessingOrder() {
//        return ProResult.success(withdrawalService.queryProcessingOrder());
//    }
//
//
///*    @PostMapping("/queryTranscationOpTypeSelectList")
//    @ApiOperation(value = "查询玩家交易订单类型下拉列表", notes = "查询玩家交易订单类型下拉列表")
//    public ProResult<List<QueryCoinTranscationOpTypeSelectListOutDto>> queryCoinTranscationOpTypeSelectList() {
//        return ProResult.success(transcationService.queryCoinTranscationOpTypeSelectList());
//    }*/
//
//    /*    @PostMapping("/queryCoinTranscationLog")
//        @ApiOperation(value = "查询玩家金币明细日志", notes = "查询玩家金币明细日志")
//        public ProResult<IPage<QueryTranscationCoinLogOutDto>> queryCoinTranscationLog(@RequestBody @Validated QueryTranscationCoinLogInDto dto) {
//            Page<QueryTranscationCoinLogOutDto> page=new Page<>(dto.getPageNo(),dto.getPageSize());
//            return ProResult.success(transcationService.queryCoinTranscationLog(page,dto));
//        }*/
//    @PostMapping("/queryTranscationDwLog")
//    @ApiOperation(value = "查询玩家充提交易日志", notes = "查询玩家充提日志")
//    public ProResult<IPage<QueryTranscationDwLogOutDto>> queryTranscationDwLog(@RequestBody @Validated QueryTranscationDwLogInDto dto) {
//        Page<QueryTranscationDwLogOutDto> page = new Page<>(dto.getPageNo(), dto.getPageSize());
//        return ProResult.success(transcationService.queryTranscationDwLog(page, dto));
//    }
//
//    @PostMapping("/queryDwDetailInfo")
//    @ApiOperation(value = "查询玩家充提交易明细", notes = "查询玩家充提交易明细")
//    public ProResult<QueryDwDetailInfoOutDto> queryDwDetailInfo(@RequestBody @Validated QueryDwDetailInfoInDto dto) {
//        return ProResult.success(transcationService.queryDwDetailInfo(dto));
//    }
//
//
//    @PostMapping("/queryTranscationBetLog")
//    @ApiOperation(value = "查询玩家投注交易日志", notes = "查询玩家投注交易日志")
//    public ProResult<IPage<QueryTranscationBetLogOutDto>> queryTranscationBetLog(@RequestBody @Validated QueryTranscationBetLogInDto dto) {
//        Page<QueryTranscationBetLogOutDto> page = new Page<>(dto.getPageNo(), dto.getPageSize());
//        return ProResult.success(transcationService.queryTranscationBetLog(page, dto));
//    }
//
//    @PostMapping("/queryTranscationBetStatic")
//    @ApiOperation(value = "查询玩家投注交易统计数据", notes = "查询玩家投注交易统计数据")
//    public ProResult<Map<String, QueryTranscationBetStatic>> queryTranscationBetStatic(@RequestBody @Validated QueryTranscationBetLogInDto dto) {
//        return ProResult.success(transcationService.queryTranscationBetStatic( dto));
//    }
//
//    @GetMapping("/getDepositWithdrawalRequired")
//    @ApiOperation(value = "查询玩家充值提现条件", notes = "查询玩家提现条件")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "limitType", value = "限制类型：1 银行卡 2 USDT", required = true, dataType = "Integer"),
//    })
//    public ProResult<WithdrawalRequiredOutDto> getDepositWithdrawalRequired(@Validated Integer limitType) {
//        return ProResult.success(withdrawalService.getDepositWithdrawalRequired(limitType));
//    }
//
//    @GetMapping("/getQueryDepositRestrictions")
//    @ApiOperation(value = "查询玩家充值条件", notes = "查询玩家充值条件")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "limitType", value = "限制类型：1 银行卡 2 USDT", required = true, dataType = "Integer"),
//    })
//    public ProResult<WithdrawalRequiredOutDto> getQueryDepositRestrictions(@Validated Integer limitType) {
//        return ProResult.success(withdrawalService.getQueryDepositRestrictions(limitType));
//    }
//}
