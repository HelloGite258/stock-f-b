package com.game.business.bankInfo;

import com.game.utils.formatting.ProResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("bankInfo")
public class BankInfoController {

    @Resource
    BankInfoService bankInfoService;

    @RequestMapping("getBankInfoList")
    public ProResult<?> getBankInfoList() {
        return ProResult.success(bankInfoService.getBankInfoList());
    }

}
