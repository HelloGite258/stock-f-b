package com.game.business.controller;

import com.game.common.annotation.token.PassToken;
import com.game.business.dto.in.CreatHashAccountAddressToPlayerInDto;
import com.game.business.service.HashApiService;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * hash第三方api调用功能
 *
 * @author Yu
 * @version 1.0
 * @since 2023-03-06 14:20
 */
@Slf4j
@RestController
@Api(tags = "hash第三方api调用功能")
@RequestMapping("/third")
public class HashApiController {

    @Resource
    private HashApiService hashApiService;

    @PostMapping("/createHashWallet")
    @PassToken
    public ProResult<?> createHashWallet(@RequestBody CreatHashAccountAddressToPlayerInDto dto) throws Exception {
        return ProResult.success(hashApiService.createHashAccountAddressToPlayer(dto));
    }


}
