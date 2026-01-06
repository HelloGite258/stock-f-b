package com.game.brazil.rechargeCard;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.rechargeCard.dto.ExchangeOrderOutDto;
import com.game.brazil.rechargeCard.dto.SubmitCardInfoDto;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.ApiOperation;
import org.jeecg.modules.system.entity.chargring.ExchangeCardInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/recharge")
public class RechargeCardController {
    @Resource
    RechargeCardService rechargeCardService;

    @PostMapping("/submit")
    @ApiOperation(value = "提交卡密充值", notes = "提交卡密充值")
    public ProResult<?> submitCardInfo(@RequestBody List<SubmitCardInfoDto> dtoList, HttpServletRequest request) {
        rechargeCardService.submitCardInfo(dtoList,request);
        return ProResult.success();
    }
    @ApiOperation(value = "卡密充值记录-分页列表查询", notes = "卡密充值记录-分页列表查询")
    @GetMapping(value = "/list")
    public ProResult<IPage<ExchangeOrderOutDto>> queryPageList(@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                         HttpServletRequest req) {
        Page<ExchangeCardInfo> page = new Page<ExchangeCardInfo>(pageNo, pageSize);
        IPage<ExchangeOrderOutDto> pageList = rechargeCardService.queryPageList(page);
        return ProResult.success(pageList);
    }

}
