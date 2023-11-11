package com.game.business.referral;

import com.game.business.referral.dto.ChangePlayerInfoOutDto;
import com.game.business.referral.dto.ChangePlayerOutDto;
import com.game.business.referral.dto.InviteConfigDto;
import com.game.business.referral.dto.InviteParamConfigDto;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface ChangePlayerInfoService {
    ChangePlayerOutDto changePlayerInfoCount();

    List<ChangePlayerInfoOutDto> effectiveBetting();

    /**
     * 获取邀请奖励信息
     * @return
     */
    InviteConfigDto queryInviteCarouseConfigList();

    /**
     * 领取对应邀请人数的奖励
     * @param inviteNum
     */
    void getInviteCarouseReward(Integer inviteNum, HttpServletRequest request);
}
