package com.hash.modules.service;

import com.hash.modules.dto.in.CreatHashAccountAddressToPlayerInDto;

public interface HashApiService {

    /**
     * 创建玩家充值钱包
     *
     * @param dto
     * @return
     */
    String createHashAccountAddressToPlayer(CreatHashAccountAddressToPlayerInDto dto) throws Exception;

}
