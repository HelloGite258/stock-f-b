package com.game.business.carouse.inviteDeposit;

import com.game.business.carouse.dto.out.InviteDepositOutDto;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;

public interface InviteDepositService {
    /**
     * 邀请充值返利 活动查询
     * @param httpServletRequest
     * @return
     */
    InviteDepositOutDto queryInviteDepositDetail(HttpServletRequest httpServletRequest);

    /**
     * 领取奖励
     * @param request
     * @return
     * @throws ParseException
     */
    BigDecimal getReward(HttpServletRequest request) throws ParseException;


}
