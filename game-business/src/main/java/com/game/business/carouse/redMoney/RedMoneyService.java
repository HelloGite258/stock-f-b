package com.game.business.carouse.redMoney;

import com.game.business.carouse.redMoney.dto.ReqMoneyQueryOutDto;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.ParseException;

public interface RedMoneyService {

    ReqMoneyQueryOutDto queryRedMoney() throws ParseException;

    BigDecimal getRedMoneyReward(HttpServletRequest request) throws ParseException;

}
