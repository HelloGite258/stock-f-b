package com.game.business.referral;

import com.game.business.referral.dto.ChangePlayerOutDto;
import com.game.business.referral.dto.InviteParamConfigDto;

import java.util.List;
import java.util.Map;

public interface ChangePlayerInfoService {
    ChangePlayerOutDto changePlayerInfoCount();

    Map effectiveBetting(Long searchDay);

    List<InviteParamConfigDto> queryInviteCarouseConfigList();

    /**
     * 领取对应邀请人数的奖励
     * @param inviteNum
     */
    void getInviteCarouseReward(Integer inviteNum);
}
