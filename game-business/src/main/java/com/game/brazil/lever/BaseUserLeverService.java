package com.game.brazil.lever;

import com.game.brazil.user.dto.UserLeverDto;
import com.game.brazil.user.dto.UserLeverVipDto;

public interface BaseUserLeverService {

    UserLeverDto getVipLever();

    UserLeverVipDto getLever(Long userId);

    /**
     * vip奖励获取
     */
    void  getVipReward();

    /**
     * vip升级
     */
    void  vipLeverUp();
}
