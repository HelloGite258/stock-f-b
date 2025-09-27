package com.game.brazil.son;

import com.game.brazil.son.dto.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface UserSonService {

    UserSonOutDto getUserSon();

    UserSonTypeOutDto getUserTypeSon(Integer type);

    UserSonTotal getUserTypeSon(Long id, UserSonInDto userSonInDto);

    void getAgentReward(HttpServletRequest request);

    List<UserSonDetailOutDto> querySonDetail(UserSonInDto userSonInDto);

    List<UserSonBonusListOutDto> queryRewardBonus(Integer type);
}
