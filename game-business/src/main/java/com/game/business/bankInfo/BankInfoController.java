package com.game.business.bankInfo;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("bankInfo")
public class BankInfoController {

    @Resource
    BankInfoService bankInfoService;

}
