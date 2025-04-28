package com.game.brazil.son;

import com.game.brazil.son.dto.*;

import java.util.List;

public interface UserSonService {

    UserSonOutDto getUserSon();

    UserSonTypeOutDto getUserTypeSon(Integer type);

    UserSonTotal getUserTypeSon(Long id, UserSonInDto userSonInDto);

    void getAgentReward();

    List<UserSonDetailOutDto> querySonDetail(UserSonInDto userSonInDto);

    List<UserSonBonusListOutDto> queryRewardBonus(Integer type);
}
