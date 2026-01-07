package com.game.brazil.user.info;

import com.game.brazil.user.dto.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author 13676
 * @date 2025/4/6
 */
public interface UserLeverService {

    UserInfo getGameUser();

    Object getTakeCard(Integer type,String bankType);

    /**
     *
     * @param type 1 默认  2全部
     * @return
     */
    Object getTakeUSDTCard(Integer type);

    Boolean putTakeCard(String takePassword);

    List<TakeUSDTCardDto> updateTakeUsdtCard(Long id);

    BigDecimal lockWithdrawAmount();

    List<VirtualPayOutDto> cardProtocolType();

    Object getWithdrawalType();
}
